package app.fitness.core.download

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

sealed interface DownloadState {
    data class Missing(val doneBytes: Long, val totalBytes: Long, val problem: Problem? = null) : DownloadState
    data class Running(val doneBytes: Long, val totalBytes: Long) : DownloadState
    data object Ready : DownloadState

    enum class Problem { Connection, Space }
}

/** The 3D files. The full app has them inside. The small app downloads them once, when the user asks for it. */
class Exercise3dFiles(context: Context, private val scope: CoroutineScope, baseUrl: String = BuildConfig.PACKS_URL) {
    /** True in the full app. */
    val bundled = !context.assets.list("3d").isNullOrEmpty()

    /** Outside Android's backup: these files can be downloaded again. */
    private val downloaded = context.noBackupFilesDir.resolve("3d")

    /** Where the files are, or null when they are inside the app. */
    val folder: File? = if (bundled) null else downloaded

    private val installer = PackInstaller(
        Json.decodeFromString<PackList>(context.assets.open("packs.json").use { it.readBytes() }.decodeToString()).packs,
        baseUrl, downloaded, context.noBackupFilesDir.resolve("3d-download"),
    )
    private val current = MutableStateFlow(if (bundled || installer.isComplete) DownloadState.Ready else missing())
    val state: StateFlow<DownloadState> = current.asStateFlow()

    fun download() {
        val before = current.value
        if (before !is DownloadState.Missing || !current.compareAndSet(before, DownloadState.Running(before.doneBytes, before.totalBytes))) return
        scope.launch(Dispatchers.IO) {
            current.value = try {
                installer.install { current.value = DownloadState.Running(it, installer.totalBytes) }
                DownloadState.Ready
            } catch (stopped: CancellationException) {
                throw stopped
            } catch (_: NoSpaceException) {
                missing(DownloadState.Problem.Space)
            } catch (_: IOException) {
                missing(DownloadState.Problem.Connection)
            }
        }
    }

    private fun missing(problem: DownloadState.Problem? = null): DownloadState =
        DownloadState.Missing(installer.doneBytes, installer.totalBytes, problem)
}
