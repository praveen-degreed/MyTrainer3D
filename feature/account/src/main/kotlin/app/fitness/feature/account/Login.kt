package app.fitness.feature.account

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.model.Backup
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.long
import java.time.LocalDate

/** The Google button with everything that follows from it. [onDone] gets the name from Google. */
@Composable
internal fun Login(model: LoginViewModel, onDone: (String) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode == Activity.RESULT_OK) model.answered(it.data) else model.reset()
    }
    LaunchedEffect(state) {
        when (val now = state) {
            is LoginState.Asking -> {
                model.waiting()
                ask.launch(IntentSenderRequest.Builder(now.question).build())
            }
            is LoginState.Done -> {
                model.reset()
                onDone(now.name)
            }
            else -> Unit
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GoogleButton(enabled = state is LoginState.Idle || state is LoginState.Problem, model::logIn)
        val text = (state as? LoginState.Problem)?.text ?: R.string.login_busy.takeIf { state is LoginState.Busy }
        if (text != null) Text(stringResource(text), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
    }
    (state as? LoginState.Found)?.let { Found(it.backup, model::load, model::keepPhone, model::reset) }
}

/** Logo, colours and font are Google's rules for this button: developers.google.com/identity/branding-guidelines */
@Composable
private fun GoogleButton(enabled: Boolean, onClick: () -> Unit) = OutlinedButton(
    onClick, Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled, RoundedCornerShape(12.dp),
    ButtonDefaults.outlinedButtonColors(Color.White, Color(0xFF1F1F1F), Color.White), border = BorderStroke(1.dp, Color(0xFF747775)),
) {
    Image(painterResource(R.drawable.google_g), null, Modifier.size(22.dp))
    Spacer(Modifier.width(10.dp))
    Text(stringResource(R.string.login_google), fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium)
}

@Composable
private fun Found(backup: Backup, onLoad: () -> Unit, onKeep: () -> Unit, onClose: () -> Unit) {
    val date = LocalDate.ofEpochDay(backup.day)
    Sheet(stringResource(R.string.login_found), stringResource(R.string.login_found_text, date.long, date.year), onClose) {
        MainButton(stringResource(R.string.login_load), onLoad, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.login_keep), onKeep, Modifier.fillMaxWidth())
        Text(stringResource(R.string.login_keep_text), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}
