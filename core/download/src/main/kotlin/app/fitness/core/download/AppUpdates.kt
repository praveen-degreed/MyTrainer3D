package app.fitness.core.download

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import kotlin.math.abs

/** [release] is newer than this app, or null. [later] is true when the user does not want to hear about it again. */
data class UpdateState(val release: AppRelease? = null, val later: Boolean = false, val step: Step = Step.Idle) {
    sealed interface Step {
        data object Idle : Step
        data object Checking : Step
        /** GitHub answered and there is nothing newer. */
        data object UpToDate : Step
        data class Downloading(val doneBytes: Long) : Step
        data object Installing : Step
        data class Failed(val problem: Problem) : Step
    }

    enum class Problem { Connection, Space, Install }

    val busy get() = step is Step.Checking || step is Step.Downloading || step is Step.Installing
}

/** New versions of the app from GitHub Releases. Nothing about the user is sent, and nothing is downloaded before a tap. */
class AppUpdates(context: Context, private val scope: CoroutineScope, private val small: Boolean, private val latestUrl: String = BuildConfig.RELEASES_URL) {
    private val app = context.applicationContext
    private val memory = app.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val folder = app.noBackupFilesDir.resolve("update")
    val installedVersion: String = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()

    private val current = MutableStateFlow(UpdateState())
    val state: StateFlow<UpdateState> = current.asStateFlow()

    init {
        val known = memory.getString(RELEASE, null)?.let { runCatching { Json.decodeFromString<AppRelease>(it) }.getOrNull() }
        show(known)
        if (current.value.release == null) scope.launch(Dispatchers.IO) { folder.deleteRecursively() }
    }

    /** Asks at most once a day. Being offline is normal, so it says nothing. */
    fun checkDaily() {
        // A clock that was moved back must not stop the checks.
        if (abs(System.currentTimeMillis() - memory.getLong(CHECKED, 0)) > DAY) work(UpdateState.Step.Checking, quiet = true) { check() }
    }

    fun checkNow() = work(UpdateState.Step.Checking) { check() }

    fun later() {
        val version = current.value.release?.version ?: return
        memory.edit { putString(LATER, version) }
        current.update { it.copy(later = true) }
    }

    fun canInstall() = app.packageManager.canRequestPackageInstalls()

    fun install() {
        val release = current.value.release ?: return
        val file = folder.resolve("${release.version}.apk")
        work(UpdateState.Step.Downloading(file.length())) {
            folder.mkdirs()
            // Android keeps its own copy while it installs.
            if (folder.usableSpace < release.bytes * 3 - file.length()) throw NoSpaceException()
            FileDownload(release.url, release.bytes, release.sha256, file).run { done -> step(UpdateState.Step.Downloading(done)) }
            step(UpdateState.Step.Installing)
            try {
                AppInstaller(app).install(file)
            } catch (_: IOException) {
                file.delete()
                return@work UpdateState.Step.Failed(UpdateState.Problem.Install)
            }
            UpdateState.Step.Idle
        }
    }

    private fun check(): UpdateState.Step {
        val connection = openConnection(latestUrl)
        val release = try {
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> parseRelease(connection.inputStream.use { it.readBytes() }.decodeToString(), small)
                HttpURLConnection.HTTP_NOT_FOUND -> null // Only test versions so far.
                else -> throw IOException("GitHub answered $code")
            }
        } catch (error: SerializationException) {
            throw IOException(error)
        } finally {
            connection.disconnect()
        }
        memory.edit {
            putLong(CHECKED, System.currentTimeMillis())
            putString(RELEASE, release?.let { Json.encodeToString(it) })
        }
        show(release)
        return if (current.value.release == null) UpdateState.Step.UpToDate else UpdateState.Step.Idle
    }

    private fun show(release: AppRelease?) = current.update {
        val newer = release?.takeIf { isNewer(it.version, installedVersion) }
        it.copy(release = newer, later = newer != null && newer.version == memory.getString(LATER, null))
    }

    private fun step(step: UpdateState.Step) = current.update { it.copy(step = step) }

    /** One thing at a time. [task] returns the step to end with. */
    private fun work(first: UpdateState.Step, quiet: Boolean = false, task: suspend () -> UpdateState.Step) {
        val before = current.value
        if (before.busy || !current.compareAndSet(before, before.copy(step = first))) return
        scope.launch(Dispatchers.IO) {
            val end = try {
                task()
            } catch (stopped: CancellationException) {
                throw stopped
            } catch (_: NoSpaceException) {
                UpdateState.Step.Failed(UpdateState.Problem.Space)
            } catch (_: IOException) {
                UpdateState.Step.Failed(UpdateState.Problem.Connection)
            }
            step(if (quiet) UpdateState.Step.Idle else end)
        }
    }

    private companion object {
        const val DAY = 24 * 60 * 60 * 1000L
        const val CHECKED = "checked"
        const val RELEASE = "release"
        const val LATER = "later"
    }
}
