package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Exercise
import app.fitness.core.model.Level
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.matches
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.Pill
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.SearchField
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.summary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One exercise for a free workout. A tap starts it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PickRoute(workouts: WorkoutRepository, exercises: ExerciseRepository, onPicked: () -> Unit, onBack: () -> Unit) {
    val model = viewModel { PickViewModel(workouts, exercises) }
    val filter by model.filter.collectAsStateWithLifecycle()
    val choices by model.choices.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().imePadding()) {
        TitleBar(stringResource(R.string.pick_exercise), onBack)
        SearchField(filter.query, stringResource(UiR.string.search_exercises), { model.filter.value = filter.copy(query = it) }, Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MuscleGroup.entries) { Pill(it.name, filter.query.isBlank() && it == filter.group, { model.filter.value = PickFilter(it) }) }
        }
        // New results start at the top.
        key(filter) {
            LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(), contentPadding = PaddingValues(20.dp, 8.dp)) {
                items(choices, { it.id }) { ExerciseRow(it.id, it.name, it.summary(), { model.pick(it, onPicked) }) }
            }
        }
    }
}

/** A search looks in all groups. */
internal data class PickFilter(val group: MuscleGroup = MuscleGroup.Chest, val query: String = "")

internal class PickViewModel(private val workouts: WorkoutRepository, exercises: ExerciseRepository) : ViewModel() {
    val filter = MutableStateFlow(PickFilter())

    /** What the user did most comes first, and then the easy ones. */
    private val all = combine(workouts.history, flow { emit(exercises.exercises()) }) { history, all ->
        val times = history.workouts.flatMap { it.exercises }.groupingBy { it.exercise }.eachCount()
        all.sortedWith(compareByDescending<Exercise> { times[it.id] ?: 0 }.thenBy { it.level ?: Level.Advanced })
    }

    val choices: StateFlow<List<Exercise>> = combine(all, filter) { all, filter ->
        all.filter { if (filter.query.isBlank()) it.group == filter.group else it.matches(filter.query) }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var picked = false

    /** A second tap while the screen closes must not add it twice. */
    fun pick(exercise: Exercise, onPicked: () -> Unit) {
        if (picked) return
        picked = true
        viewModelScope.launch {
            workouts.pick(exercise)
            onPicked()
        }
    }
}
