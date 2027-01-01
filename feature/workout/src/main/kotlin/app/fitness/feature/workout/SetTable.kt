package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Goal
import app.fitness.core.model.hasWeight
import app.fitness.core.ui.NumberField
import app.fitness.core.ui.kg
import app.fitness.core.ui.text
import app.fitness.core.ui.R as UiR

private val Corner = RoundedCornerShape(10.dp)

@Composable
internal fun SetTable(state: WorkoutState, model: WorkoutViewModel) {
    val item = state.session.exercise
    val weight = state.exercise.hasWeight
    val unit = stringResource(
        when (item.goal.unit) {
            Goal.Unit.Reps -> R.string.reps
            Goal.Unit.Seconds -> R.string.seconds
            Goal.Unit.Minutes -> R.string.minutes
        },
    )
    val last = state.last?.takeIf { it.unit == item.goal.unit }
    // With large text "last time" gets a line of its own.
    val wide = LocalDensity.current.fontScale <= 1.3f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Line {
            Head(R.string.set, Modifier.width(36.dp))
            if (wide) Head(UiR.string.last_time, Modifier.weight(1.2f))
            if (weight) Head(UiR.string.kg, Modifier.weight(1f), TextAlign.Center)
            Text(unit, Modifier.weight(1f), MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
            Box(Modifier.width(48.dp))
        }
        item.sets.forEachIndexed { i, set ->
            val before = last?.sets?.getOrNull(i)?.text(last.unit)
            Column(Modifier.clip(Corner).background(if (set.done) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent).padding(vertical = 4.dp)) {
                Line {
                    Text("${i + 1}", Modifier.width(36.dp).padding(start = 8.dp), style = MaterialTheme.typography.headlineMedium)
                    if (wide) Text(before ?: "–", Modifier.weight(1.2f), MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    if (weight) NumberField(set.weight, stringResource(R.string.set_kg, i + 1), true, Modifier.weight(1f)) { kg -> model.change { it.setWeight(i, kg) } }
                    NumberField(set.amount.toDouble().takeIf { it > 0 }, stringResource(R.string.set_amount, i + 1, unit), false, Modifier.weight(1f)) { amount ->
                        model.change { it.setAmount(i, amount?.toInt() ?: 0) }
                    }
                    Tick(i, set.done, set.done || set.amount > 0) { model.tick(i) }
                }
                if (!wide && before != null) Text(stringResource(R.string.last_time_was, before), Modifier.padding(start = 8.dp), MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Line(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically, content)

@Composable
private fun Head(text: Int, modifier: Modifier, align: TextAlign = TextAlign.Start) =
    Text(stringResource(text), modifier, MaterialTheme.colorScheme.onSurfaceVariant, textAlign = align, softWrap = false, overflow = TextOverflow.Visible, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun Tick(index: Int, done: Boolean, enabled: Boolean, onTick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(if (done) R.string.set_undo else R.string.set_finish, index + 1)
    val focus = LocalFocusManager.current
    Box(
        Modifier.size(48.dp).clip(Corner).background(if (done) colors.primary else colors.surface).border(2.dp, if (done) colors.primary else colors.outline, Corner)
            .toggleable(done, enabled, Role.Checkbox) { focus.clearFocus(); onTick() }.semantics { contentDescription = label },
        Alignment.Center,
    ) { Icon(painterResource(UiR.drawable.ic_check), null, tint = if (done) colors.onPrimary else if (enabled) colors.onSurface else colors.outline) }
}
