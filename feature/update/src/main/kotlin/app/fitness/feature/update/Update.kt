package app.fitness.feature.update

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.download.AppRelease
import app.fitness.core.download.AppUpdates
import app.fitness.core.download.UpdateState
import app.fitness.core.download.UpdateState.Step
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR

/** Tells that a newer version is ready. Hidden after "Later", until the next version. */
@Composable
fun UpdateCard(updates: AppUpdates) {
    val state by updates.state.collectAsStateWithLifecycle()
    val release = state.release
    if (release != null && (!state.later || state.step is Step.Downloading)) UpdateOffer(state, release, updates, updates::later)
}

/** The version of this app, and a way to look for a newer one. */
@Composable
fun VersionInfo(updates: AppUpdates) {
    val state by updates.state.collectAsStateWithLifecycle()
    val release = state.release
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(UiR.string.version_title, updates.installedVersion), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.version_text))
        if (release != null) UpdateOffer(state, release, updates, onLater = null)
        else {
            val result = when (state.step) {
                Step.Checking -> R.string.version_checking
                Step.UpToDate -> R.string.version_latest
                is Step.Failed -> R.string.version_offline
                else -> null
            }
            if (result != null) Text(stringResource(result), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
            QuietButton(stringResource(R.string.version_check), updates::checkNow, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UpdateOffer(state: UpdateState, release: AppRelease, updates: AppUpdates, onLater: (() -> Unit)?) = Column(
    Modifier.fillMaxWidth().padding(vertical = 8.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp)).padding(16.dp),
    Arrangement.spacedBy(8.dp),
) {
    val context = LocalContext.current
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { if (updates.canInstall()) updates.install() }
    val step = state.step
    Text(stringResource(R.string.update_title, release.version), style = MaterialTheme.typography.headlineMedium)
    when (step) {
        is Step.Downloading -> {
            Text(stringResource(R.string.update_downloading, step.doneBytes.megabytes, release.bytes.megabytes), style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator({ step.doneBytes.toFloat() / release.bytes }, Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.surface)
            Text(stringResource(R.string.update_downloading_text))
            return@Column
        }
        Step.Installing -> {
            Text(stringResource(R.string.update_installing))
            return@Column
        }
        is Step.Failed -> Text(stringResource(step.problem.text), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
        else -> Unit
    }
    for (note in release.notes.take(5)) Text("• $note")
    Text(stringResource(R.string.update_text, release.bytes.megabytes), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onLater != null) QuietButton(stringResource(R.string.update_later), onLater, Modifier.weight(1f))
        MainButton(stringResource(R.string.update_button), {
            if (updates.canInstall()) updates.install()
            else settings.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri()))
        }, Modifier.weight(1f))
    }
}

private val UpdateState.Problem.text
    get() = when (this) {
        UpdateState.Problem.Connection -> R.string.update_problem_connection
        UpdateState.Problem.Space -> R.string.update_problem_space
        UpdateState.Problem.Install -> R.string.update_problem_install
    }

private val Long.megabytes get() = (this / 1_000_000).toInt()
