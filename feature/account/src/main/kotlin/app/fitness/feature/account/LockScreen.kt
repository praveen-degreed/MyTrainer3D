package app.fitness.feature.account

import android.app.Activity
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK
import android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.AutoBackupStatus
import app.fitness.core.data.Preferences
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import kotlinx.coroutines.launch

/** The finger, the face, or the PIN of the phone. */
private const val WAYS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

/** False when the phone itself has no lock. */
internal fun Context.canLock() = getSystemService(BiometricManager::class.java).canAuthenticate(WAYS) == BiometricManager.BIOMETRIC_SUCCESS

/** Lets Android ask for the finger. It tells the app only yes or no. */
internal fun Activity.askFinger(stop: CancellationSignal, onYes: () -> Unit) =
    BiometricPrompt.Builder(this).setTitle(getString(R.string.lock_title)).setAllowedAuthenticators(WAYS).build()
        .authenticate(stop, mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onYes()
        })

/** In the place of the whole app, until the phone knows the user. */
@Composable
fun LockScreen(onUnlock: () -> Unit) {
    val activity = LocalActivity.current ?: return
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stop = remember { CancellationSignal() }
    // Someone who took the lock off the phone had to know its PIN, so they may come in.
    fun ask() = if (activity.canLock()) activity.askFinger(stop, onUnlock) else onUnlock()
    LaunchedEffect(Unit) { lifecycle.withResumed { ask() } }
    DisposableEffect(Unit) { onDispose { stop.cancel() } }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
        Arrangement.spacedBy(20.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(56.dp))
        Text(stringResource(R.string.lock_locked), Modifier.semantics { heading() }, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
        MainButton(stringResource(R.string.lock_open), ::ask, Modifier.fillMaxWidth())
    }
}

/** Asks once, after the login, if the app should lock. */
@Composable
fun LockOffer(preferences: Preferences, auto: AutoBackup) {
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()
    val status by auto.status.collectAsStateWithLifecycle(AutoBackupStatus())
    // On until it is read, so the question never flashes.
    val lock by preferences.lock.collectAsStateWithLifecycle(true)
    if (!status.inCloud || lock != null || !activity.canLock()) return
    fun choose(on: Boolean) = scope.launch { preferences.setLock(on) }
    Sheet(stringResource(R.string.lock_offer), stringResource(R.string.lock_hint), { choose(false) }) {
        MainButton(stringResource(R.string.lock_turn_on), { activity.askFinger(CancellationSignal()) { choose(true) } }, Modifier.fillMaxWidth())
        QuietButton(stringResource(app.fitness.core.ui.R.string.not_now), { choose(false) }, Modifier.fillMaxWidth())
    }
}

/** With the lock on, the list of open apps shows no picture of the app. */
@Composable
fun HideInRecents(preferences: Preferences) {
    val activity = LocalActivity.current ?: return
    val lock by preferences.lock.collectAsStateWithLifecycle(null)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) LaunchedEffect(lock) { activity.setRecentsScreenshotEnabled(lock != true) }
}
