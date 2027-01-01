package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.fitness.core.model.SetTimer
import java.util.Locale
import kotlinx.coroutines.delay

/** Milliseconds now, a few times a second while the screen is visible. */
@Composable
private fun rememberNow(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                delay(250)
            }
        }
    }
    return now
}

/** Seconds since [start]. */
@Composable
internal fun seconds(start: Long) = ((rememberNow() - start) / 1000).coerceAtLeast(0)

/** Such as "1:05" or "1:02:05". */
internal fun clock(seconds: Long): String {
    val (h, m, s) = Triple(seconds / 3600, seconds / 60 % 60, seconds % 60)
    return if (h > 0) String.format(Locale.ENGLISH, "%d:%02d:%02d", h, m, s) else String.format(Locale.ENGLISH, "%d:%02d", m, s)
}

@Composable
internal fun TimerBar(timer: SetTimer, onChange: (Int) -> Unit, onStop: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val left = (timer.endsAt - rememberNow()).coerceAtLeast(0)
    Column(Modifier.fillMaxWidth().background(colors.secondary)) {
        LinearProgressIndicator({ left / 1000f / timer.seconds.coerceAtLeast(1) }, Modifier.fillMaxWidth(), color = colors.primary, trackColor = colors.secondary, drawStopIndicator = {})
        Row(Modifier.heightIn(min = 64.dp).padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(if (timer.work == null) R.string.timer_rest else R.string.timer_work), color = colors.onSecondary, style = MaterialTheme.typography.bodyMedium)
                Text(clock((left + 999) / 1000), color = colors.onSecondary, style = MaterialTheme.typography.headlineMedium)
            }
            Action(R.string.timer_less) { onChange(-15) }
            Action(R.string.timer_more) { onChange(15) }
            Action(if (timer.work == null) R.string.timer_skip else R.string.timer_stop, onStop)
        }
    }
}

@Composable
private fun Action(text: Int, onClick: () -> Unit) =
    TextButton(onClick, Modifier.heightIn(min = 48.dp)) { Text(stringResource(text), color = MaterialTheme.colorScheme.onSecondary) }
