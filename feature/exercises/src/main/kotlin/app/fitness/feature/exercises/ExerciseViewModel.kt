package app.fitness.feature.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class ExerciseState(val exercise: Exercise, val saved: Boolean, val body: Body, val last: FinishedWorkout?)

internal class ExerciseViewModel(private val id: String, repository: ExerciseRepository, private val preferences: Preferences, workouts: WorkoutRepository) : ViewModel() {
    /** Null until it is loaded. */
    val state: StateFlow<ExerciseState?> =
        combine(flow { emit(repository.exercise(id)) }, preferences.savedExercises, preferences.body, workouts.history) { exercise, saved, body, history ->
            exercise?.let { ExerciseState(it, id in saved, body, history.lastWorkoutWith(id)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleSaved() {
        viewModelScope.launch { preferences.toggleSaved(id) }
    }

    fun show(body: Body) {
        viewModelScope.launch { preferences.setBody(body) }
    }
}
