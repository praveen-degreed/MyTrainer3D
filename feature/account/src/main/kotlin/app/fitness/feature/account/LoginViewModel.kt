package app.fitness.feature.account

import android.content.Intent
import android.content.IntentSender
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.BackupFile
import app.fitness.core.data.BackupRepository
import app.fitness.core.google.GoogleAccount
import app.fitness.core.google.LoginStep
import app.fitness.core.model.Backup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

internal sealed interface LoginState {
    data object Idle : LoginState
    data object Busy : LoginState

    /** Google asks the user which account, and if the app may use it. */
    data class Asking(val question: IntentSender) : LoginState

    /** An earlier backup. Nothing is saved or replaced before the user chooses. */
    data class Found(val backup: Backup) : LoginState
    data class Problem(@param:StringRes val text: Int) : LoginState

    /** Logged in, and the backup is on. */
    data class Done(val name: String) : LoginState
}

internal class LoginViewModel(private val google: GoogleAccount, private val backups: BackupRepository, private val auto: AutoBackup) : ViewModel() {
    private val current = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = current
    private var name = ""

    fun logIn() = work { next(google.logIn()) }

    fun answered(answer: Intent?) = work { next(google.finish(answer)) }

    fun load() {
        val backup = (current.value as? LoginState.Found)?.backup ?: return
        work {
            try {
                backups.restore(backup)
                auto.resume(AutoBackup.CLOUD)
                LoginState.Done(name)
            } catch (_: IOException) {
                LoginState.Problem(R.string.login_not_loaded)
            }
        }
    }

    fun keepPhone() = work { keep() }

    fun waiting() {
        current.value = LoginState.Busy
    }

    fun reset() {
        current.value = LoginState.Idle
    }

    private suspend fun next(step: LoginStep): LoginState = when (step) {
        LoginStep.Done -> connect()
        is LoginStep.Ask -> LoginState.Asking(step.question)
        LoginStep.NoInternet -> LoginState.Problem(R.string.login_no_internet)
        LoginStep.NotAllowed -> LoginState.Problem(R.string.login_not_allowed)
        LoginStep.NotPossible -> LoginState.Problem(R.string.login_not_possible)
    }

    private suspend fun connect(): LoginState = try {
        name = google.name()
        // The phone that already saves there has the newest data.
        val found = if (auto.status.first().inCloud) null else google.read()?.let(backups::read)
        when {
            found is BackupFile.Ready && !found.backup.isEmpty -> LoginState.Found(found.backup)
            found == BackupFile.TooNew -> LoginState.Problem(R.string.login_too_new)
            else -> keep()
        }
    } catch (_: IOException) {
        LoginState.Problem(R.string.login_no_internet)
    }

    private suspend fun keep() = if (auto.turnOn(AutoBackup.CLOUD)) LoginState.Done(name) else LoginState.Problem(R.string.login_no_internet)

    private fun work(job: suspend () -> LoginState) {
        current.value = LoginState.Busy
        viewModelScope.launch { current.value = job() }
    }
}
