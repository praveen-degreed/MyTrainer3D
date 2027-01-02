package app.fitness.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.model.groups
import app.fitness.core.ui.BodyPicture
import app.fitness.core.ui.DayRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.fullName
import app.fitness.core.ui.title
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The training days of this week. [onAdded] gets the key of a missed workout that the user did after all. */
@Composable
fun PlanRoute(
    plans: PlanRepository, workouts: WorkoutRepository, exercises: ExerciseRepository, onDay: (LocalDate) -> Unit, onFinished: (Long) -> Unit,
    onWorkout: () -> Unit, onAdded: (Long) -> Unit, onTemplates: () -> Unit, onChange: () -> Unit,
) {
    val model = viewModel { WeekViewModel(plans, workouts, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    /** The day that the user is asked about. */
    var asking by rememberSaveable { mutableStateOf<Long?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        val now = state ?: return@Column
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(stringResource(R.string.week_this), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            if (now.empty) NoPlan(onTemplates)
            if (now.days.isEmpty()) return@Column
            val count = now.days.size
            Text(pluralStringResource(R.plurals.week_done, count, now.days.count { it.done != null }, count), color = MaterialTheme.colorScheme.onSurfaceVariant)
            for (day in now.days) TrainingDay(day, now) {
                when (day.state(now.today)) {
                    DayStatus.Done -> onFinished(day.done!!.startedAt)
                    DayStatus.Missed -> asking = day.date.toEpochDay()
                    DayStatus.Today -> model.start(day.workout, onWorkout)
                    DayStatus.Later -> onDay(day.date)
                }
            }
            if (count < 7) Text(stringResource(R.string.week_rest), Modifier.padding(vertical = 14.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        QuietButton(stringResource(R.string.plan_change), onChange, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp))
        val missed = now.days.find { it.date.toEpochDay() == asking } ?: return@Column
        val close = { asking = null }
        Sheet(stringResource(R.string.missed_title, missed.date.dayOfWeek.fullName), missed.workout.title(), close) {
            MainButton(stringResource(R.string.missed_yes), { close(); model.add(missed, onAdded) }, Modifier.fillMaxWidth())
            QuietButton(stringResource(R.string.missed_no), close, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun TrainingDay(day: WeekState.Day, week: WeekState, onClick: () -> Unit) {
    val state = day.state(week.today)
    val detail = when (state) {
        DayStatus.Done -> stringResource(UiR.string.done)
        DayStatus.Missed -> stringResource(R.string.missed)
        DayStatus.Today -> stringResource(if (week.training) R.string.today_continue else R.string.today_start)
        DayStatus.Later -> day.workout.exercises.size.let { pluralStringResource(UiR.plurals.exercises, it, it) }
    }
    DayRow(day.date, state == DayStatus.Today, day.done?.title() ?: day.workout.title(), detail, onClick) {
        if (state == DayStatus.Done) Icon(painterResource(UiR.drawable.ic_check), null, tint = MaterialTheme.colorScheme.primary)
        // Very big text needs the room.
        if (LocalDensity.current.fontScale < 1.6f) BodyPicture(day.done?.groups(week.exercises) ?: day.workout.groups(week.exercises), 88.dp)
    }
}

internal enum class DayStatus { Done, Missed, Today, Later }

/** [days] are those with a planned or a finished workout. */
internal data class WeekState(val today: LocalDate, val days: List<Day>, val empty: Boolean, val training: Boolean, val exercises: Map<String, Exercise>) {
    data class Day(val date: LocalDate, val workout: Workout, val done: FinishedWorkout?) {
        fun state(today: LocalDate) = if (done != null) DayStatus.Done else if (date < today) DayStatus.Missed else if (date == today) DayStatus.Today else DayStatus.Later
    }
}

internal class WeekViewModel(plans: PlanRepository, private val workouts: WorkoutRepository, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. The date is read again each time the screen comes back. */
    val state: StateFlow<WeekState?> = combine(
        plans.plan, workouts.history, workouts.session, flow { emit(LocalDate.now()) }, flow { emit(exercises.exercises().associateBy { it.id }) },
    ) { plan, history, session, today, all ->
        val days = DayOfWeek.entries.map(Week.of(today)::date).map { WeekState.Day(it, plan.workout(it), history.on(it)) }
        WeekState(today, days.filter { it.done != null || !it.workout.isRest }, plan.schedule.isEmpty, session != null, all)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    /** A workout that is going on goes on. */
    fun start(workout: Workout, onStarted: () -> Unit) {
        viewModelScope.launch {
            workouts.start(workout)
            onStarted()
        }
    }

    fun add(day: WeekState.Day, onAdded: (Long) -> Unit) {
        viewModelScope.launch { onAdded(workouts.addPast(day.workout, day.date)) }
    }
}
