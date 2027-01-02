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
import app.fitness.core.model.Session
import app.fitness.core.model.Tracker
import app.fitness.core.model.Workout
import app.fitness.core.model.cardioMinutes
import app.fitness.core.model.groups
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [workout] is the plan of today and [done] what was finished today. [next] is the training day after today. */
internal data class TodayState(
    val date: LocalDate, val part: DayPart, val workout: Workout, val done: FinishedWorkout?, val next: Pair<LocalDate, Workout>?, val hasPlan: Boolean, val session: Session?, val exercises: Map<String, Exercise>,
    val log: DayLog, val lastWeight: Point?, val cardio: Int, val trackers: Set<Tracker>, val profile: Profile,
) {
    val training get() = session != null
    val trained get() = session?.groups(exercises).orEmpty()
}

internal class TodayViewModel(
    plans: PlanRepository, private val workouts: WorkoutRepository, private val diary: DiaryRepository,
    exercises: ExerciseRepository, private val preferences: Preferences,
) : ViewModel() {
    /** The date is read again each time the screen comes back. */
    private val days = combine(plans.plan, workouts.history, workouts.session, flow { emit(LocalDateTime.now()) }) { plan, history, session, now ->
        val today = now.toLocalDate()
        TodayState(
            today, DayPart.of(now.toLocalTime()), plan.workout(today), history.on(today), plan.nextAfter(today), !plan.schedule.isEmpty, session, emptyMap(), DayLog(), null, history.cardioMinutes(today), emptySet(), Profile(),
        )
    }

    /** Null until it is loaded. */
    val state: StateFlow<TodayState?> = combine(
        days, diary.diary, preferences.trackers, preferences.profile, flow { emit(exercises.exercises().associateBy { it.id }) },
    ) { state, diary, trackers, profile, all ->
        state.copy(exercises = all, log = diary[state.date], lastWeight = diary.lastWeightBefore(state.date), trackers = trackers, profile = profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    fun start(onStarted: () -> Unit) {
        val workout = state.value?.workout ?: return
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
