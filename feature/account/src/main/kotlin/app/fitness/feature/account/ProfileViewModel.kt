package app.fitness.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.AutoBackupStatus
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.DayLog
import app.fitness.core.model.DayPart
import app.fitness.core.model.Point
import app.fitness.core.model.Profile
import app.fitness.core.model.Tracker
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.model.cardioMinutes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/** [minutes] are all active minutes of today, and [workouts] is how many are planned this week. */
internal data class ProfileState(
    val date: LocalDate, val part: DayPart, val workout: Workout, val done: Boolean, val training: Boolean, val workouts: Int,
    val log: DayLog, val minutes: Int, val weight: Point?,
    val profile: Profile = Profile(), val trackers: Set<Tracker> = emptySet(), val lock: Boolean = false, val backup: AutoBackupStatus = AutoBackupStatus(),
)

internal class ProfileViewModel(
    plans: PlanRepository, private val workouts: WorkoutRepository, diary: DiaryRepository, private val preferences: Preferences, auto: AutoBackup,
) : ViewModel() {
    /** The time is read again each time the screen comes back. */
    private val today = combine(plans.plan, workouts.history, workouts.session, diary.diary, flow { emit(LocalDateTime.now()) }) { plan, history, session, diary, now ->
        val date = now.toLocalDate()
        val week = Week.of(date)
        val log = diary[date]
        ProfileState(
            date, DayPart.of(now.toLocalTime()), plan.workout(week, date.dayOfWeek), history.on(date) != null, session != null, plan.week(week).count { !it.isRest },
            log, log.minutes + history.cardioMinutes(date), log.weight?.let { Point(date, it) } ?: diary.lastWeightBefore(date),
        )
    }

    /** Null until it is loaded. */
    val state: StateFlow<ProfileState?> = combine(today, preferences.profile, preferences.trackers, preferences.lock, auto.status) { state, profile, trackers, lock, backup ->
        state.copy(profile = profile, trackers = trackers, lock = lock == true, backup = backup)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    fun start(onStarted: () -> Unit) {
        val workout = state.value?.workout ?: return
        viewModelScope.launch {
            workouts.start(workout)
            onStarted()
        }
    }

    fun lock(on: Boolean) {
        viewModelScope.launch { preferences.setLock(on) }
    }

    /** The user's own words stay. */
    fun suggest(name: String) {
        viewModelScope.launch {
            val now = preferences.profile.first()
            if (now.name.isEmpty()) preferences.setProfile(now.copy(name = name))
        }
    }
}
