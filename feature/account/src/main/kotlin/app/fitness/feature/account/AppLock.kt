package app.fitness.feature.account

import android.os.SystemClock
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A short look at another app does not lock. */
private const val SHORT = 60_000L

/** Decides when the app asks for the finger. Create it only once. */
class AppLock(preferences: Preferences, workouts: WorkoutRepository, private val scope: CoroutineScope) {
    private val needed = combine(preferences.lock, workouts.session) { lock, session ->
        { lock == true && session?.isBusy(System.currentTimeMillis()) != true }
    }.stateIn(scope, SharingStarted.Eagerly, null)
    private val current = MutableStateFlow<Boolean?>(null)
    private var leftAt: Long? = null

    /** Null until it is known, right after the start. */
    val locked: StateFlow<Boolean?> = current

    /** The app came to the front. */
    fun opened() {
        val left = leftAt
        if (current.value == true || left != null && SystemClock.elapsedRealtime() - left < SHORT) return
        val check = needed.value
        if (check != null) current.value = check()
        else scope.launch { current.value = needed.filterNotNull().first()() }
    }

    fun left() {
        leftAt = SystemClock.elapsedRealtime()
    }

    fun unlock() {
        current.value = false
    }
}
