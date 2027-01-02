package app.fitness.feature.workout

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import app.fitness.core.model.DoneSet
import app.fitness.core.model.SetTimer
import app.fitness.core.model.next
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.kg
import app.fitness.core.ui.text

/** Only the time, and what comes next. */
@Composable
internal fun RestScreen(state: WorkoutState, timer: SetTimer, onMore: () -> Unit, onSkip: () -> Unit) {
    LightSystemBars()
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(colors.secondary).statusBarsPadding().navigationBarsPadding().padding(20.dp)) {
        state.best?.let { best ->
            Column(Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(16.dp)).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.best_now), color = colors.primary, style = MaterialTheme.typography.headlineMedium)
                val name = state.exercises[best.exercise]?.name.orEmpty()
                Text(stringResource(R.string.best_now_text, name, best.weight.kg), textAlign = TextAlign.Center)
            }
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), Arrangement.Center, Alignment.CenterHorizontally) {
            Text(stringResource(R.string.timer_rest), color = colors.onSecondary, style = MaterialTheme.typography.headlineMedium)
            Countdown(timer, colors.onSecondary)
            OutlinedButton(onMore, Modifier.padding(top = 8.dp).heightIn(min = 52.dp), border = BorderStroke(2.dp, colors.outline)) {
                Text(stringResource(R.string.rest_more), color = colors.onSecondary)
            }
        }
        Next(state)
        Button(
            onSkip, Modifier.fillMaxWidth().heightIn(min = 64.dp), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.onSurface),
        ) { Text(stringResource(R.string.skip_rest)) }
    }
}

@Composable
private fun Next(state: WorkoutState) = Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
    val colors = MaterialTheme.colorScheme
    val item = state.session.exercise
    val index = item.nextSet ?: return@Row
    ExercisePicture(item.exercise, Modifier.size(84.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceVariant))
    Column(Modifier.weight(1f)) {
        Text(stringResource(R.string.next), color = colors.outline)
        Text(state.exercise.name, color = colors.onSecondary, style = MaterialTheme.typography.titleMedium)
        val set = item.sets[index].let { DoneSet(it.weight, it.amount) }.text(item.goal.unit)
        Text("${stringResource(R.string.set_of, index + 1, item.sets.size)} · $set", color = colors.onSecondary)
    }
}

/** White icons at the top of the phone, for a dark screen. */
@Composable
private fun LightSystemBars() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        val (status, navigation) = bars.isAppearanceLightStatusBars to bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = false
        bars.isAppearanceLightNavigationBars = false
        onDispose {
            bars.isAppearanceLightStatusBars = status
            bars.isAppearanceLightNavigationBars = navigation
        }
    }
}
