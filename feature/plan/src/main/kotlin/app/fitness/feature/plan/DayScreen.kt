package app.fitness.feature.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Goal
import app.fitness.core.model.PlannedExercise
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.Stepper
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.amount
import app.fitness.core.ui.long
import app.fitness.core.ui.range
import app.fitness.core.ui.target
import app.fitness.core.ui.title
import java.time.DayOfWeek
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

@Composable
fun DayRoute(
    date: LocalDate, plans: PlanRepository, workouts: WorkoutRepository, exercises: ExerciseRepository,
    onExercise: (String) -> Unit, onWorkout: () -> Unit, onClose: () -> Unit,
) {
    val model = viewModel { DayViewModel(date, plans, workouts, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    val choices by model.choices.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
        val day = state ?: return@Column
        val picker = day.picker
        if (picker != null) PickerScreen(day, picker, choices, model::changePicker, model::choose, onExercise)
        else DayScreen(day, model, onExercise, onWorkout, onClose)
        if (day.pending != null) ScopeSheet(day.thisWeek, { model.commit(it, onClose) }, model::keepEditing)
    }
}

/** What is open on top of the day. */
private enum class Open { Nothing, Leave, Move, Copy }

@Composable
private fun DayScreen(state: DayState, model: DayViewModel, onExercise: (String) -> Unit, onWorkout: () -> Unit, onClose: () -> Unit) {
    var open by rememberSaveable { mutableStateOf(Open.Nothing) }
    /** Index of the exercise being changed, or -1. */
    var item by rememberSaveable { mutableStateOf(-1) }
    val close = { if (state.edited) open = Open.Leave else onClose() }
    BackHandler(state.edited) { close() }
    TitleBar(state.date.long, close, icon = UiR.drawable.ic_close, backLabel = stringResource(R.string.day_close)) {
        TextButton(model::save, enabled = state.edited) { Text(stringResource(R.string.save)) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(state.draft.name, model::rename, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.day_name)) }, singleLine = true)
        Text(if (state.draft.isRest) stringResource(R.string.day_rest) else state.draft.amount(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column {
            state.draft.exercises.forEachIndexed { i, planned ->
                val name = state.nameOf(planned)
                ExerciseRow(planned.exercise, name, planned.target(), { item = i }) {
                    if (i > 0) IconAction(UiR.drawable.ic_up, stringResource(R.string.move_up, name), { model.moveUp(i) })
                }
            }
        }
        val add = { model.pick(null) }
        if (state.edited || state.saved.isRest || state.training) MainButton(stringResource(R.string.add_exercise), add, Modifier.fillMaxWidth())
        else {
            MainButton(stringResource(R.string.start_now), { model.start(onWorkout) }, Modifier.fillMaxWidth())
            QuietButton(stringResource(R.string.add_exercise), add, Modifier.fillMaxWidth())
        }
        if (!state.draft.isRest) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuietButton(stringResource(R.string.move), { open = Open.Move }, Modifier.weight(1f))
            QuietButton(stringResource(R.string.copy), { open = Open.Copy }, Modifier.weight(1f))
            QuietButton(stringResource(UiR.string.rest_day), model::rest, Modifier.weight(1f))
        }
    }
    val none = { open = Open.Nothing }
    when (open) {
        Open.Nothing -> Unit
        Open.Leave -> Sheet(stringResource(R.string.leave_title), stringResource(R.string.leave_text), none) {
            MainButton(stringResource(R.string.keep_editing), none, Modifier.fillMaxWidth())
            QuietButton(stringResource(R.string.leave), onClose, Modifier.fillMaxWidth())
        }
        Open.Move -> OtherDay(state, R.string.move_title, R.string.move_text, { none(); model.moveTo(it) }, none)
        Open.Copy -> OtherDay(state, R.string.copy_title, R.string.copy_text, { none(); model.copyTo(it) }, none)
    }
    state.draft.exercises.getOrNull(item)?.let { planned ->
        val closeItem = { item = -1 }
        ItemSheet(
            state.nameOf(planned), planned, { model.change(item, it) }, { onExercise(planned.exercise) },
            { model.pick(item); closeItem() }, { model.remove(item); closeItem() }, closeItem,
        )
    }
}

private fun DayState.nameOf(planned: PlannedExercise) = exercises[planned.exercise]?.name ?: planned.exercise

@Composable
private fun OtherDay(state: DayState, title: Int, text: Int, onDay: (DayOfWeek) -> Unit, onClose: () -> Unit) = Sheet(stringResource(title), stringResource(text), onClose) {
    Column {
        for (day in DayOfWeek.entries) if (day != state.date.dayOfWeek) DayChoice(day, state.week[day.ordinal].title()) { onDay(day) }
    }
}

@Composable
private fun ItemSheet(
    name: String, item: PlannedExercise, onChange: (PlannedExercise) -> Unit,
    onForm: () -> Unit, onSwap: () -> Unit, onRemove: () -> Unit, onClose: () -> Unit,
) = Sheet(name, null, onClose) {
    fun less(value: PlannedExercise?) = value?.let { { onChange(it) } }
    if (!item.isCardio) Stepper(stringResource(R.string.item_sets), "${item.sets}", less(item.copy(sets = item.sets - 1).takeIf { it.sets > 0 }), { onChange(item.copy(sets = item.sets + 1)) })
    val unit = when (item.goal.unit) {
        Goal.Unit.Reps -> R.string.item_reps
        Goal.Unit.Seconds -> R.string.item_seconds
        Goal.Unit.Minutes -> R.string.item_minutes
    }
    Stepper(stringResource(unit), item.goal.range, less(item.goal.step(up = false)?.let { item.copy(goal = it) }), { onChange(item.copy(goal = item.goal.step(up = true)!!)) })
    if (!item.isCardio) Stepper(stringResource(R.string.item_rest), "${item.rest}", less(item.copy(rest = item.rest - 15).takeIf { it.rest >= 0 }), { onChange(item.copy(rest = item.rest + 15)) })
    MainButton(stringResource(UiR.string.done), onClose, Modifier.fillMaxWidth())
    QuietButton(stringResource(R.string.item_form), onForm, Modifier.fillMaxWidth())
    QuietButton(stringResource(R.string.item_swap), onSwap, Modifier.fillMaxWidth())
    QuietButton(stringResource(R.string.item_remove), onRemove, Modifier.fillMaxWidth())
}
