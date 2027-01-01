package app.fitness.feature.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.download.DownloadState
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton

/** Offers the one-time 3D download. Nothing is downloaded before the user taps. */
@Composable
fun SetupRoute(files: Exercise3dFiles, onDone: () -> Unit) {
    val state by files.state.collectAsStateWithLifecycle()
    SetupScreen(state, files::download, onDone)
}

@Composable
internal fun SetupScreen(state: DownloadState, onDownload: () -> Unit, onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding().padding(32.dp), Alignment.Center) {
            ExercisePicture("barbell-squat", Modifier.size(240.dp))
        }
        Column(Modifier.padding(20.dp).navigationBarsPadding(), Arrangement.spacedBy(12.dp)) {
            val title = if (state is DownloadState.Ready) R.string.setup_ready else R.string.setup_title
            Text(stringResource(title), style = MaterialTheme.typography.headlineLarge)
            when (state) {
                is DownloadState.Missing -> Missing(state, onDownload, onDone)
                is DownloadState.Running -> Running(state, onDone)
                DownloadState.Ready -> MainButton(stringResource(R.string.setup_see_exercises), onDone, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Missing(state: DownloadState.Missing, onDownload: () -> Unit, onDone: () -> Unit) {
    val problem = when (state.problem) {
        DownloadState.Problem.Connection -> R.string.setup_problem_connection
        DownloadState.Problem.Space -> R.string.setup_problem_space
        null -> null
    }
    Text(stringResource(problem ?: R.string.setup_text), style = MaterialTheme.typography.bodyLarge)
    val started = state.doneBytes > 0
    val size = if (started) stringResource(R.string.setup_progress, state.doneBytes.megabytes, state.totalBytes.megabytes)
    else stringResource(R.string.setup_size, state.totalBytes.megabytes)
    Text(size, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val action = if (started) stringResource(R.string.setup_continue) else stringResource(R.string.setup_download, state.totalBytes.megabytes)
    MainButton(action, onDownload, Modifier.fillMaxWidth().padding(top = 8.dp))
    QuietButton(stringResource(R.string.setup_later), onDone, Modifier.fillMaxWidth())
}

@Composable
private fun Running(state: DownloadState.Running, onDone: () -> Unit) {
    LinearProgressIndicator(
        { state.doneBytes.toFloat() / state.totalBytes }, Modifier.fillMaxWidth().height(12.dp).padding(vertical = 2.dp),
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
    Text(stringResource(R.string.setup_progress, state.doneBytes.megabytes, state.totalBytes.megabytes), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(R.string.setup_keep_open), style = MaterialTheme.typography.bodyLarge)
    QuietButton(stringResource(R.string.setup_look_around), onDone, Modifier.fillMaxWidth().padding(top = 8.dp))
}

private val Long.megabytes get() = (this / 1_000_000).toInt()
