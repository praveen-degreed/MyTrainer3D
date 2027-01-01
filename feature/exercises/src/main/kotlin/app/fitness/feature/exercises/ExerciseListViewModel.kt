package app.fitness.feature.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.model.ExerciseSection
import app.fitness.core.model.GroupBy
import app.fitness.core.model.matches
import app.fitness.core.model.sections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** [section] is the only one to show, or null for all. */
internal data class ExerciseFilter(val query: String = "", val by: GroupBy = GroupBy.Muscle, val section: Section? = null) {
    /** Its own type, because the key of the "not set" section is null. */
    data class Section(val key: String?)
}

/** [filter] is the one these [sections] belong to. [keys] are all sections of the grouping, so a search never hides a choice. */
internal data class ExerciseListState(
    val loading: Boolean = true,
    val filter: ExerciseFilter = ExerciseFilter(),
    val keys: List<String?> = emptyList(),
    val sections: List<ExerciseSection> = emptyList(),
)

internal class ExerciseListViewModel(repository: ExerciseRepository, preferences: Preferences) : ViewModel() {
    private val chosen = MutableStateFlow(ExerciseFilter())
    val filter: StateFlow<ExerciseFilter> = chosen

    val state: StateFlow<ExerciseListState> =
        combine(flow { emit(repository.exercises()) }, preferences.savedExercises, chosen) { exercises, saved, filter ->
            val all = exercises.sections(filter.by, saved)
            val found = all
                .filter { filter.section == null || it.key == filter.section.key }
                .map { section -> section.copy(exercises = section.exercises.filter { it.matches(filter.query) }) }
                .filter { it.exercises.isNotEmpty() }
            ExerciseListState(loading = false, filter = filter, keys = all.map { it.key }, sections = found)
        }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseListState())

    fun search(query: String) = chosen.update { it.copy(query = query) }
    fun groupBy(by: GroupBy) = chosen.update { it.copy(by = by, section = null) }
    fun show(section: ExerciseFilter.Section?) = chosen.update { it.copy(section = section) }
}
