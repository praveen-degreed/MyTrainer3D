package app.fitness.core.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.datastore.dataStoreFile
import app.fitness.core.model.Backup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import java.io.File
import java.security.MessageDigest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** [file] is null when it is off. [saved] tells which data is in the file, [savedAt] is in milliseconds. */
@Serializable
data class AutoBackupStatus(val file: String? = null, val saved: String? = null, val savedAt: Long? = null, val failed: Boolean = false)

/**
 * Saves a backup by itself, to a file that the user chose once, such as in their Google Drive.
 * It saves soon after a change. What it missed, because the app was closed or the file could not be written, it saves at the next start or change.
 * Create it only once.
 */
class AutoBackup internal constructor(
    file: File, private val content: Flow<Backup>, scope: CoroutineScope, private val access: FileAccess, wait: Duration = 5.seconds,
) {
    constructor(context: Context, backups: BackupRepository, scope: CoroutineScope) :
        this(context.dataStoreFile("auto_backup.json"), backups.content, scope, PhoneFiles(context, backups))

    /** The chosen file, as a test can replace it. */
    internal interface FileAccess {
        /** Asks the phone to let the app write to the file also after a restart. False when the place does not allow that. */
        fun keep(file: String): Boolean
        fun release(file: String)
        suspend fun write(file: String, backup: Backup): Boolean
    }

    private val store = jsonStore(file, AutoBackupStatus.serializer(), AutoBackupStatus())
    private val writing = Mutex()
    val status: Flow<AutoBackupStatus> = store.data

    init {
        scope.launch {
            @OptIn(FlowPreview::class)
            combine(store.data.map { it.file }.distinctUntilChanged(), content, ::Pair).debounce(wait).collect { (file, backup) ->
                // An app without data must not replace a good backup.
                if (file != null && !backup.isEmpty) save(backup)
            }
        }
    }

    /** False when the app cannot save to this file by itself. Then nothing changes. */
    suspend fun turnOn(file: String): Boolean = writing.withLock {
        val backup = content.first()
        val old = store.data.first().file
        if (!access.keep(file)) return false
        if (!access.write(file, backup)) {
            if (file != old) access.release(file)
            return false
        }
        store.updateData { AutoBackupStatus(file, backup.fingerprint, System.currentTimeMillis()) }
        if (old != null && old != file) access.release(old)
        true
    }

    suspend fun turnOff() = writing.withLock {
        store.updateData { old ->
            old.file?.let(access::release)
            AutoBackupStatus()
        }
        Unit
    }

    private suspend fun save(backup: Backup) = writing.withLock {
        val now = store.data.first()
        val file = now.file ?: return@withLock
        val fingerprint = backup.fingerprint
        if (now.saved == fingerprint && !now.failed) return@withLock
        val done = access.write(file, backup)
        store.updateData { if (done) AutoBackupStatus(file, fingerprint, System.currentTimeMillis()) else it.copy(failed = true) }
    }
}

private class PhoneFiles(context: Context, private val backups: BackupRepository) : AutoBackup.FileAccess {
    private val files = context.applicationContext.contentResolver

    override fun keep(file: String) = try {
        files.takePersistableUriPermission(Uri.parse(file), Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        true
    } catch (_: SecurityException) {
        false
    }

    override fun release(file: String) = try {
        files.releasePersistableUriPermission(Uri.parse(file), Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    } catch (_: SecurityException) {
        // The phone had already taken it back.
    }

    override suspend fun write(file: String, backup: Backup) = backups.write(Uri.parse(file), backup)
}

/** The same data gives the same text, whatever the day is. */
private val Backup.fingerprint: String
    get() = MessageDigest.getInstance("SHA-256").digest(encodeBackup(copy(day = 0)).encodeToByteArray()).toHexString()
