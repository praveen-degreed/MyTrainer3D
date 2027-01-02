package app.fitness.feature.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Exercise
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.model.groups
import app.fitness.core.ui.BodyPicture
import app.fitness.core.ui.LinkRow
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.fullName
import app.fitness.core.ui.short
import app.fitness.core.ui.title
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Any workout of the week or of the user's templates, or one exercise after the other. */
@Composable
fun ChooseRoute(plans: PlanRepository, workouts: WorkoutRepository, exercises: ExerciseRepository, onStarted: () -> Unit, onPick: () -> Unit, onBack: () -> Unit) {
    val model = viewModel { ChooseViewModel(plans, workouts, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    WorkoutList(stringResource(R.string.choose_title), state, { model.start(it, onStarted) }, onBack) {
        LinkRow(stringResource(R.string.pick_free), stringResource(R.string.pick_free_hint), onPick)
    }
}

/** Writes down a workout of an earlier day: first the day, then what it was. [onAdded] gets its key. */
@Composable
fun PastRoute(plans: PlanRepository, workouts: WorkoutRepository, exercises: ExerciseRepository, onAdded: (Long) -> Unit, onBack: () -> Unit) {
    val model = viewModel { ChooseViewModel(plans, workouts, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    var day by rememberSaveable { mutableStateOf<Long?>(null) }
    val chosen = day?.let(LocalDate::ofEpochDay)
    if (chosen == null) return DayList({ day = it.toEpochDay() }, onBack)
    val back = { day = null }
    BackHandler(onBack = back)
    WorkoutList(stringResource(R.string.past_what), state, { model.addPast(it, chosen, onAdded) }, back)
}

@Composable
private fun WorkoutList(title: String, state: Choices?, onWorkout: (Workout) -> Unit, onBack: () -> Unit, end: @Composable () -> Unit = {}) = Page(title, onBack) {
    if (state == null) return@Page
    for (workout in state.workouts) {
        val count = workout.exercises.size
        LinkRow(workout.title(), pluralStringResource(UiR.plurals.exercises, count, count), { onWorkout(workout) }) { BodyPicture(workout.groups(state.exercises), 76.dp) }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
    end()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayList(onDay: (LocalDate) -> Unit, onBack: () -> Unit) = Page(stringResource(R.string.past_day), onBack) {
    var other by rememberSaveable { mutableStateOf(false) }
    val today = LocalDate.now()
    for (ago in 1L..3L) {
        val date = today.minusDays(ago)
        LinkRow(if (ago == 1L) stringResource(R.string.yesterday) else date.dayOfWeek.fullName, date.short, { onDay(date) })
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
    LinkRow(stringResource(R.string.other_day), null, { other = true })
    if (!other) return@Page
    // The calendar counts days in UTC.
    val days = rememberDatePickerState(selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis / DAY <= today.toEpochDay()
        override fun isSelectableYear(year: Int) = year <= today.year
    })
    DatePickerDialog(
        { other = false },
        { TextButton({ days.selectedDateMillis?.let { onDay(LocalDate.ofEpochDay(it / DAY)) } }, enabled = days.selectedDateMillis != null) { Text(stringResource(R.string.use_day)) } },
        dismissButton = { TextButton({ other = false }) { Text(stringResource(UiR.string.close)) } },
    ) { DatePicker(days, title = null, headline = null, showModeToggle = false) }
}

private const val DAY = 24 * 60 * 60 * 1000L

/** A question at the top and its answers below. */
@Composable
private fun Page(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        TitleBar(title, onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp).navigationBarsPadding(), content = content)
    }

internal data class Choices(val workouts: List<Workout>, val exercises: Map<String, Exercise>)

internal class ChooseViewModel(plans: PlanRepository, private val workouts: WorkoutRepository, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. Without a plan there are the workouts of the first ready-made one. */
    val state: StateFlow<Choices?> = plans.plan.map { plan ->
        val own = plan.workouts(Week.of(LocalDate.now()))
        Choices(own.ifEmpty { plans.readyMadeTemplates().first().days.filter { !it.isRest } }, exercises.exercises().associateBy { it.id })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun start(workout: Workout, onStarted: () -> Unit) {
        viewModelScope.launch {
            workouts.start(workout)
            onStarted()
        }
    }

    fun addPast(workout: Workout, date: LocalDate, onAdded: (Long) -> Unit) {
        viewModelScope.launch { onAdded(workouts.addPast(workout, date)) }
    }
}
