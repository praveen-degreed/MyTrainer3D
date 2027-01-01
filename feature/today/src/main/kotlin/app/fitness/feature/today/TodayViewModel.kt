package app.fitness.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.DayLog
import app.fitness.core.model.DayPart
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.Point
import app.fitness.core.model.Profile
import app.fitness.core.model.Tracker
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.model.cardioMinutes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class TodayState(
    val date: LocalDate, val part: DayPart, val week: List<Day>, val hasPlan: Boolean, val training: Boolean, val exercises: Map<String, Exercise>,
    val log: DayLog, val lastWeight: Point?, val cardio: Int, val trackers: Set<Tracker>, val profile: Profile,
) {
    /** [done] is the last workout that was finished on this day. */
    data class Day(val date: LocalDate, val workout: Workout, val done: FinishedWorkout?)

    val today get() = week[date.dayOfWeek.ordinal]
}

internal class TodayViewModel(
    plans: PlanRepository, private val workouts: WorkoutRepository, private val diary: DiaryRepository,
    exercises: ExerciseRepository, private val preferences: Preferences,
) : ViewModel() {
    /** The date is read again each time the screen comes back. */
    private val days = combine(plans.plan, workouts.history, workouts.session, flow { emit(LocalDateTime.now()) }) { plan, history, session, now ->
        val today = now.toLocalDate()
        val week = Week.of(today)
        val days = DayOfWeek.entries.map { TodayState.Day(week.date(it), plan.workout(week, it), history.on(week.date(it))) }
        TodayState(
            today, DayPart.of(now.toLocalTime()), days, !plan.schedule.isEmpty, session != null, emptyMap(), DayLog(), null, history.cardioMinutes(today), emptySet(), Profile(),
        )
    }

    /** Null until it is loaded. */
    val state: StateFlow<TodayState?> = combine(
        days, diary.diary, preferences.trackers, preferences.profile, flow { emit(exercises.exercises().associateBy { it.id }) },
    ) { state, diary, trackers, profile, all ->
        state.copy(exercises = all, log = diary[state.date], lastWeight = diary.lastWeightBefore(state.date), trackers = trackers, profile = profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    fun start(onStarted: () -> Unit) {
        val workout = state.value?.today?.workout ?: return
        viewModelScope.launch {
            workouts.start(workout)
            onStarted()
        }
    }

    fun write(change: (DayLog) -> DayLog) {
        diary.change(state.value?.date ?: return, change)
    }

    fun toggle(tracker: Tracker) {
        viewModelScope.launch { preferences.toggle(tracker) }
    }
}
