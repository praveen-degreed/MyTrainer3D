package app.fitness.feature.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Difficulty
import app.fitness.core.model.Exercise
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.ExerciseSearchField
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.Pill
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.summary
import app.fitness.core.ui.R as UiR

@Composable
internal fun PickerScreen(
    state: DayState, picker: Picker, choices: List<Exercise>,
    onPicker: (Picker?) -> Unit, onChoose: (Exercise) -> Unit, onExercise: (String) -> Unit,
) {
    val swapping = state.swapping
    val close = { onPicker(null) }
    BackHandler(onBack = close)
    TitleBar(if (swapping == null) stringResource(R.string.pick_title) else stringResource(R.string.swap_title, swapping.name), close) {
        if (swapping == null) TextButton(close) { Text(stringResource(R.string.done)) }
    }
    ExerciseSearchField(picker.query, { onPicker(picker.copy(query = it)) }, Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(state.filters) { Pill(it.label(), it == picker.filter, { onPicker(picker.copy(filter = it)) }) }
    }
    // New results start at the top.
    key(picker.filter, picker.query) {
        LazyColumn(Modifier.fillMaxWidth(), rememberLazyListState(), PaddingValues(20.dp, 8.dp)) {
            item {
                Text(stringResource(if (choices.isEmpty()) R.string.pick_none else R.string.pick_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(choices, { it.id }) { ExerciseRow(it.id, it.name, it.summary(), { onExercise(it.id) }) { Choose(it, swapping != null, it.id in state.draft, onChoose) } }
        }
    }
}

@Composable
private fun Choose(exercise: Exercise, swap: Boolean, added: Boolean, onChoose: (Exercise) -> Unit) {
    if (swap) {
        val label = stringResource(R.string.pick_swap, exercise.name)
        TextButton({ onChoose(exercise) }, Modifier.semantics { contentDescription = label }) { Text(stringResource(R.string.pick_use)) }
    } else IconAction(
        if (added) UiR.drawable.ic_check else UiR.drawable.ic_plus, stringResource(if (added) R.string.pick_remove else R.string.pick_add, exercise.name),
        { onChoose(exercise) }, tint = if (added) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun PickFilter.label() = when (this) {
    PickFilter.All -> stringResource(R.string.all)
    PickFilter.Cardio -> stringResource(R.string.cardio)
    is PickFilter.OfLevel -> level.name
    is PickFilter.Swap -> stringResource(
        when (difficulty) {
            Difficulty.Similar -> R.string.similar
            Difficulty.Easier -> R.string.easier
            Difficulty.Harder -> R.string.harder
        },
    )
}
