package app.fitness.feature.workout

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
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

/** Such as "1:05". */
private fun clock(seconds: Long) = String.format(Locale.ENGLISH, "%d:%02d", seconds / 60, seconds % 60)

@Composable
internal fun Countdown(timer: SetTimer, color: Color, modifier: Modifier = Modifier) {
    val left = (timer.endsAt - rememberNow()).coerceAtLeast(0)
    Text(clock((left + 999) / 1000), modifier, color, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 120.sp, lineHeight = 124.sp))
}
