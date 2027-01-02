package app.fitness.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Body
import app.fitness.core.model.Difficulty
import app.fitness.core.model.Exercise
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.NewBest
import app.fitness.core.model.Session
import app.fitness.core.model.alternativesTo
import app.fitness.core.model.groups
import app.fitness.core.model.matches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [exercise] is the one on screen. [best] is a record that the last set has just made. [trained] is what is done already. */
internal data class WorkoutState(
    val session: Session, val exercises: Map<String, Exercise>, val exercise: Exercise, val body: Body,
    val best: NewBest?, val trained: Set<MuscleGroup>,
)

internal data class Swap(val query: String = "", val difficulty: Difficulty = Difficulty.Similar)

internal class WorkoutViewModel(private val workouts: WorkoutRepository, private val exercises: ExerciseRepository, preferences: Preferences) : ViewModel() {
    val swap = MutableStateFlow<Swap?>(null)

    /** Null until it is loaded, and when no workout is going on. */
    val state: StateFlow<WorkoutState?> = combine(
        workouts.session, workouts.history, preferences.body, flow { emit(exercises.exercises().associateBy { it.id }) },
    ) { session, history, body, all ->
        val exercise = session?.let { all[it.exercise.exercise] } ?: return@combine null
        WorkoutState(session, all, exercise, body, session.newBest(history), session.groups(all))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val choices: StateFlow<List<Exercise>> = combine(state, swap) { state, swap ->
        if (state == null || swap == null) return@combine emptyList()
        val used = state.session.exercises.map { it.exercise }
        state.exercises.values.toList().alternativesTo(state.exercise, swap.difficulty).filter { it.id !in used && it.matches(swap.query) }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun isOver() = workouts.session.first() == null

    fun change(change: (Session) -> Session) = workouts.change(change)
    fun setDone() = change { session -> session.exercise.nextSet?.let { session.tick(it, now()) } ?: session }
    fun undo() = change { it.undoLastSet(now()) }
    fun startTimer() = change { it.startSetTimer(now()) }
    fun changeTimer(seconds: Int) = change { it.changeTimer(seconds, now()) }

    fun swapFor(exercise: Exercise) {
        viewModelScope.launch {
            val history = workouts.history.first()
            change { it.swap(exercise, history) }
            swap.value = null
        }
    }

    fun finish(onSaved: (Long) -> Unit) {
        viewModelScope.launch { workouts.finish()?.let { onSaved(it.startedAt) } }
    }

    fun stop() = workouts.stop()

    private fun now() = System.currentTimeMillis()
}
