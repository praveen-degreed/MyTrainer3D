package app.fitness.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.fitness.core.model.DayLog
import app.fitness.core.model.Tracker
import app.fitness.core.ui.NumberField
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Stepper
import app.fitness.core.ui.kg
import app.fitness.core.ui.short
import app.fitness.core.ui.R as UiR

/** Where the first tap starts, so nobody has to count up from zero. */
private const val USUAL_SLEEP = 7.0

@Composable
internal fun DailyTracker(state: TodayState, onWrite: ((DayLog) -> DayLog) -> Unit, onToggle: (Tracker) -> Unit) = Column(Modifier.padding(top = 16.dp)) {
    val log = state.log
    fun less(possible: Boolean, change: (DayLog) -> DayLog): (() -> Unit)? = if (possible) ({ onWrite(change) }) else null
    Text(stringResource(R.string.tracker), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.weight), style = MaterialTheme.typography.titleMedium)
            Hint(state.lastWeight?.let { stringResource(R.string.weight_last, it.value.kg, it.date.short) } ?: stringResource(R.string.weight_first))
        }
        NumberField(log.weight, stringResource(R.string.weight_label), true, Modifier.width(96.dp)) { kg -> onWrite { it.copy(weight = kg) } }
        Text(stringResource(UiR.string.kg))
    }
    Stepper(stringResource(R.string.active_minutes), "${log.minutes}", less(log.minutes > 0) { it.copy(minutes = (it.minutes - 5).coerceAtLeast(0)) }, { onWrite { it.copy(minutes = it.minutes + 5) } })
    Hint(if (state.cardio > 0) stringResource(R.string.minutes_cardio, state.cardio) else stringResource(R.string.minutes_hint))
    if (Tracker.Water in state.trackers) {
        Stepper(stringResource(R.string.water), "${log.water}", less(log.water > 0) { it.copy(water = (it.water - 1).coerceAtLeast(0)) }, { onWrite { it.copy(water = it.water + 1) } })
    }
    if (Tracker.Sleep in state.trackers) {
        Stepper(stringResource(R.string.sleep), log.sleep.kg, less(log.sleep > 0) { it.copy(sleep = (it.sleep - 0.5).coerceAtLeast(0.0)) }, { onWrite { it.copy(sleep = if (it.sleep == 0.0) USUAL_SLEEP else (it.sleep + 0.5).coerceAtMost(24.0)) } })
    }
    // The text is kept here while typing, so the cursor never jumps.
    var note by rememberSaveable(state.date) { mutableStateOf(log.note) }
    OutlinedTextField(
        note, { text -> note = text; onWrite { it.copy(note = text) } }, Modifier.fillMaxWidth().padding(top = 10.dp),
        label = { Text(stringResource(R.string.note)) }, placeholder = { Text(stringResource(R.string.note_hint)) },
    )
    Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
        val water = if (Tracker.Water in state.trackers) R.string.hide_water else R.string.show_water
        val sleep = if (Tracker.Sleep in state.trackers) R.string.hide_sleep else R.string.show_sleep
        QuietButton(stringResource(water), { onToggle(Tracker.Water) }, Modifier.weight(1f))
        QuietButton(stringResource(sleep), { onToggle(Tracker.Sleep) }, Modifier.weight(1f))
    }
}

@Composable
private fun Hint(text: String) = Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
