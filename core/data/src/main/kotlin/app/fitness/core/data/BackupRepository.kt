package app.fitness.core.data

import android.content.Context
import android.net.Uri
import app.fitness.core.model.Backup
import app.fitness.core.model.Profile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.time.LocalDate

/** What a file turned out to be. */
sealed interface BackupFile {
    data class Ready(val backup: Backup) : BackupFile
    data object NotABackup : BackupFile

    /** Made by a newer version of the app. */
    data object TooNew : BackupFile
    data object Unreadable : BackupFile
}

/** Saves everything of the user to a file that they choose, such as in their Google Drive, and brings it back. */
class BackupRepository(
    context: Context, private val plans: PlanRepository, private val meals: MealRepository, private val diary: DiaryRepository,
    private val workouts: WorkoutRepository, private val preferences: Preferences,
) {
    private val files = context.applicationContext.contentResolver

    /** Everything of the user as it is now, and again after each change. */
    internal val content: Flow<Backup> = combine(
        combine(plans.plan, meals.plan, diary.diary, workouts.history) { plan, meals, diary, history ->
            Backup(Backup.APP, Backup.VERSION, LocalDate.now().toEpochDay(), plan, meals, diary, history)
        },
        preferences.savedExercises, preferences.profile, preferences.trackers,
    ) { backup, saved, profile, trackers -> backup.copy(savedExercises = saved, body = profile.body, trackers = trackers, name = profile.name) }

    /** False when the file could not be written. */
    suspend fun write(file: Uri): Boolean = write(file, content.first())

    internal suspend fun write(file: Uri, backup: Backup): Boolean = withFile(false) {
        // "wt" also cuts off what is left of a longer file.
        val output = files.openOutputStream(file, "wt") ?: throw IOException("No file")
        output.use { it.write(encodeBackup(backup).encodeToByteArray()) }
        true
    }

    /** Only looks at the file. Nothing changes before [restore]. */
    suspend fun read(file: Uri): BackupFile = withFile(BackupFile.Unreadable) {
        val input = files.openInputStream(file) ?: throw IOException("No file")
        input.use { readBackup(it) }
    }

    /** The same for the text of a [CloudFile]. */
    fun read(text: String): BackupFile = decodeBackup(text)

    /** Replaces everything of the user. */
    suspend fun restore(backup: Backup) {
        plans.update { backup.plan }
        meals.update { backup.meals }
        diary.replace(backup.diary)
        workouts.replaceHistory(backup.history)
        preferences.replace(backup.savedExercises, Profile(backup.name, backup.body), backup.trackers)
    }

    /** The app that keeps the chosen file can fail in its own ways. */
    private suspend fun <T> withFile(failed: T, work: () -> T): T = withContext(Dispatchers.IO) {
        try {
            work()
        } catch (_: IOException) {
            failed
        } catch (_: RuntimeException) {
            failed
        }
    }
}

/** Enough for many years of training. It stops a film from filling the memory. */
private const val MAX_BYTES = 20 * 1024 * 1024
private val json = Json { ignoreUnknownKeys = true }

@Serializable
private data class Header(val app: String, val version: Int)

internal fun encodeBackup(backup: Backup): String = json.encodeToString(backup)

internal fun readBackup(input: InputStream): BackupFile {
    val bytes = ByteArrayOutputStream()
    val part = ByteArray(64 * 1024)
    while (true) {
        val count = input.read(part)
        if (count < 0) return decodeBackup(bytes.toByteArray().decodeToString())
        bytes.write(part, 0, count)
        if (bytes.size() > MAX_BYTES) return BackupFile.NotABackup
    }
}

internal fun decodeBackup(text: String): BackupFile = try {
    val header = json.decodeFromString<Header>(text)
    when {
        header.app != Backup.APP -> BackupFile.NotABackup
        header.version > Backup.VERSION -> BackupFile.TooNew
        else -> BackupFile.Ready(json.decodeFromString<Backup>(text))
    }
} catch (_: IllegalArgumentException) {
    BackupFile.NotABackup
}
