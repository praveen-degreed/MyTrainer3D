package app.fitness.feature.about

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.BackupFile
import app.fitness.core.data.BackupRepository
import app.fitness.core.model.Backup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

internal sealed interface BackupState {
    data object Idle : BackupState
    data object Saved : BackupState
    data object NotSaved : BackupState

    /** The file is good. It waits for a yes. */
    data class Asking(val backup: Backup) : BackupState
    data object Loaded : BackupState
    data object NotLoaded : BackupState
    data object NotABackup : BackupState
    data object TooNew : BackupState
    data object Unreadable : BackupState

    /** Automatic backup does not work with the chosen place. */
    data object NoAutomatic : BackupState
}

internal class BackupViewModel(private val backups: BackupRepository, private val auto: AutoBackup) : ViewModel() {
    /** Null until it is read. */
    val automatic = auto.status.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val current = MutableStateFlow<BackupState>(BackupState.Idle)
    val state: StateFlow<BackupState> = current

    fun turnOn(file: Uri) = work { if (auto.turnOn(file.toString())) BackupState.Idle else BackupState.NoAutomatic }

    fun turnOff() = work {
        auto.turnOff()
        BackupState.Idle
    }

    fun save(file: Uri) = work { if (backups.write(file)) BackupState.Saved else BackupState.NotSaved }

    fun open(file: Uri) = work {
        when (val found = backups.read(file)) {
            is BackupFile.Ready -> BackupState.Asking(found.backup)
            BackupFile.NotABackup -> BackupState.NotABackup
            BackupFile.TooNew -> BackupState.TooNew
            BackupFile.Unreadable -> BackupState.Unreadable
        }
    }

    fun load() {
        val backup = (current.value as? BackupState.Asking)?.backup ?: return
        work {
            try {
                backups.restore(backup)
                BackupState.Loaded
            } catch (_: IOException) {
                BackupState.NotLoaded
            }
        }
    }

    fun cancel() {
        current.value = BackupState.Idle
    }

    private fun work(job: suspend () -> BackupState) {
        current.value = BackupState.Idle
        viewModelScope.launch { current.value = job() }
    }
}
