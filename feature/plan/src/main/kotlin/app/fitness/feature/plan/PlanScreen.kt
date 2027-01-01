package app.fitness.feature.plan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.MealRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Week
import app.fitness.core.ui.DayRow
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Segments
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.short
import app.fitness.core.ui.title
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

/** [meals] draws the meals of a week. It is only shown when the user has a diet chart. */
@Composable
fun PlanRoute(
    plans: PlanRepository, workouts: WorkoutRepository, food: MealRepository, onDay: (LocalDate) -> Unit, onFinished: (Long) -> Unit,
    onTemplates: () -> Unit, onDiet: () -> Unit, onSettings: () -> Unit, meals: @Composable (Week) -> Unit,
) {
    val model = viewModel { PlanViewModel(plans, workouts, food) }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        state?.let { PlanScreen(it, model::moveWeek, onDay, onFinished, onTemplates, onDiet, onSettings, model::saveTemplate, meals) }
    }
}

private enum class Part { Workouts, Meals }

@Composable
internal fun PlanScreen(
    state: PlanState, onMoveWeek: (Int) -> Unit, onDay: (LocalDate) -> Unit, onFinished: (Long) -> Unit,
    onTemplates: () -> Unit, onDiet: () -> Unit, onSettings: () -> Unit, onSaveTemplate: (String) -> Unit, meals: @Composable (Week) -> Unit,
) {
    var naming by rememberSaveable { mutableStateOf(false) }
    var wanted by rememberSaveable { mutableStateOf(Part.Workouts) }
    val part = if (state.hasMeals) wanted else Part.Workouts
    Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.plan_title), Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            if (part == Part.Meals) QuietButton(stringResource(R.string.change_chart), onDiet)
            else if (!state.empty) QuietButton(stringResource(R.string.templates), onTemplates)
            IconAction(UiR.drawable.ic_settings, stringResource(UiR.string.settings), onSettings, Modifier.offset(x = 12.dp))
        }
        if (state.hasMeals) {
            Segments(Part.entries, part, { stringResource(if (it == Part.Workouts) R.string.workouts else R.string.meals) }, { wanted = it }, Modifier.padding(top = 8.dp))
        }
        if (state.empty && part == Part.Workouts) NoPlan(onTemplates)
        WeekPicker(state, onMoveWeek)
        if (part == Part.Meals) return@Column meals(state.week)
        for (day in state.days) WorkoutDay(day, day.date == state.today) { day.done?.let { onFinished(it.startedAt) } ?: onDay(day.date) }
        if (state.days.any { !it.workout.isRest }) {
            QuietButton(stringResource(R.string.save_template), { naming = true }, Modifier.fillMaxWidth().padding(top = 20.dp))
        }
        if (!state.hasMeals) QuietButton(stringResource(R.string.add_diet), { wanted = Part.Meals; onDiet() }, Modifier.fillMaxWidth().padding(top = 20.dp))
    }
    if (naming) TemplateName({ naming = false }, onSaveTemplate)
}

@Composable
private fun NoPlan(onTemplates: () -> Unit) = Column(
    Modifier.fillMaxWidth().padding(vertical = 12.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp)).padding(16.dp),
    Arrangement.spacedBy(8.dp),
) {
    Text(stringResource(R.string.plan_empty_title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.plan_empty))
    MainButton(stringResource(R.string.plan_choose), onTemplates, Modifier.fillMaxWidth())
}

@Composable
private fun WeekPicker(state: PlanState, onMove: (Int) -> Unit) = Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    val first = state.weeksAhead == 0
    val off = MaterialTheme.colorScheme.outline
    IconAction(UiR.drawable.ic_back, stringResource(R.string.week_previous), { onMove(-1) }, enabled = !first, tint = if (first) off else MaterialTheme.colorScheme.onSurface)
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        val name = when (state.weeksAhead) {
            0 -> stringResource(R.string.week_this)
            1 -> stringResource(R.string.week_next)
            else -> stringResource(R.string.week_in, state.weeksAhead)
        }
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.week_range, state.days.first().date.short, state.days.last().date.short), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    IconAction(UiR.drawable.ic_chevron_right, stringResource(R.string.week_later), { onMove(1) })
}

@Composable
private fun WorkoutDay(day: PlanState.Day, today: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val done = day.done
    val workout = day.workout
    val count = workout.exercises.size
    val detail = when {
        done != null -> stringResource(UiR.string.done)
        workout.isRest -> stringResource(R.string.rest_hint)
        else -> pluralStringResource(R.plurals.exercises, count, count)
    }
    DayRow(day.date, today, done?.title() ?: workout.title(), detail, onClick, changed = day.changed && done == null, quiet = done == null && workout.isRest) {
        if (done != null) Icon(painterResource(UiR.drawable.ic_check), null, tint = colors.primary)
        (done?.exercises?.first()?.exercise ?: workout.exercises.firstOrNull()?.exercise)?.let {
            ExercisePicture(it, Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceVariant))
        }
    }
}

@Composable
private fun TemplateName(onClose: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val fallback = stringResource(R.string.template_default_name)
    val saved = stringResource(R.string.template_saved)
    val context = LocalContext.current
    Sheet(stringResource(R.string.save_template), stringResource(R.string.save_template_text), onClose) {
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.template_name)) }, singleLine = true)
        MainButton(stringResource(UiR.string.save), {
            onSave(name.trim().ifEmpty { fallback })
            Toast.makeText(context, saved, Toast.LENGTH_SHORT).show()
            onClose()
        }, Modifier.fillMaxWidth())
    }
}
