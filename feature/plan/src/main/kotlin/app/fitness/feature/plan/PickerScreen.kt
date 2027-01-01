package app.fitness.feature.plan

import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.Exercise
import app.fitness.core.ui.ExercisePicker
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.UseButton
import app.fitness.core.ui.label
import app.fitness.core.ui.R as UiR

@Composable
internal fun PickerScreen(
    state: DayState, picker: Picker, choices: List<Exercise>,
    onPicker: (Picker?) -> Unit, onChoose: (Exercise) -> Unit, onExercise: (String) -> Unit,
) {
    val swapping = state.swapping
    val close = { onPicker(null) }
    BackHandler(onBack = close)
    ExercisePicker(
        if (swapping == null) stringResource(R.string.pick_title) else stringResource(UiR.string.swap_title, swapping.name),
        picker.query, state.filters, picker.filter, choices, { it.label() },
        { onPicker(picker.copy(query = it)) }, { onPicker(picker.copy(filter = it)) }, onExercise, close,
        actions = { if (swapping == null) TextButton(close) { Text(stringResource(UiR.string.done)) } },
    ) { if (swapping != null) UseButton(it) { onChoose(it) } else AddAction(it, it.id in state.draft) { onChoose(it) } }
}

@Composable
private fun AddAction(exercise: Exercise, added: Boolean, onClick: () -> Unit) = IconAction(
    if (added) UiR.drawable.ic_check else UiR.drawable.ic_plus, stringResource(if (added) R.string.pick_remove else R.string.pick_add, exercise.name),
    onClick, tint = if (added) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
)

@Composable
private fun PickFilter.label() = when (this) {
    PickFilter.All -> stringResource(R.string.all)
    PickFilter.Cardio -> stringResource(R.string.cardio)
    is PickFilter.OfLevel -> level.name
    is PickFilter.Swap -> difficulty.label()
}
