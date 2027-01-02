package app.fitness.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.tiredGroups
import app.fitness.core.ui.BodyPicture
import app.fitness.core.ui.LinkRow
import app.fitness.core.ui.R as UiR
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Which muscles are tired, and what to train next. */
@Composable
fun ProgressRoute(workouts: WorkoutRepository, exercises: ExerciseRepository, onPast: () -> Unit, onCharts: () -> Unit) {
    val model = viewModel { MusclesViewModel(workouts, exercises) }
    val state by model.tired.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        val tired = state ?: return@Column
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(stringResource(R.string.muscles_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.muscles_text), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                BodyPicture(tired, 280.dp, Modifier.padding(vertical = 20.dp))
                val rested = MuscleGroup.entries - tired - MuscleGroup.Cardio
                val names = rested.map { it.name.lowercase() }
                val title = when {
                    tired.isEmpty() -> stringResource(R.string.rested_all)
                    rested.isEmpty() -> stringResource(R.string.rested_none)
                    names.size == 1 -> stringResource(R.string.next_group, names[0])
                    else -> stringResource(R.string.next_group, stringResource(R.string.or, names.dropLast(1).joinToString(), names.last()))
                }
                Text(title, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
                val text = if (tired.isEmpty()) R.string.rested_all_text else if (rested.isEmpty()) R.string.rested_none_text else R.string.next_group_text
                Text(stringResource(text), Modifier.padding(top = 4.dp), MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            LinkRow(stringResource(UiR.string.add_past), null, onPast)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LinkRow(stringResource(R.string.charts), null, onCharts)
        }
    }
}

internal class MusclesViewModel(workouts: WorkoutRepository, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. The date is read again each time the screen comes back. */
    val tired: StateFlow<Set<MuscleGroup>?> = combine(workouts.history, flow { emit(LocalDate.now()) }, flow { emit(exercises.exercises().associateBy { it.id }) }) { history, today, all ->
        history.tiredGroups(today, all)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)
}
