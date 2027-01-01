package app.fitness.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.model.Exercise
import app.fitness.core.model.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [example] shows what the chosen body looks like. */
internal data class NameAndBodyState(val profile: Profile, val example: Exercise?)

internal class NameAndBodyViewModel(private val preferences: Preferences, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. */
    val state: StateFlow<NameAndBodyState?> =
        combine(preferences.profile, flow { emit(exercises.exercise(EXAMPLE)) }, ::NameAndBodyState).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun save(profile: Profile, onSaved: () -> Unit) {
        viewModelScope.launch {
            preferences.setProfile(profile)
            onSaved()
        }
    }
}

private const val EXAMPLE = "barbell-squat"
