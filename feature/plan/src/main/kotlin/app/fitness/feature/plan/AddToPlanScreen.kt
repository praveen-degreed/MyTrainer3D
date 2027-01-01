package app.fitness.feature.plan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.model.EditScope
import app.fitness.core.model.Exercise
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.ui.DayChoice
import app.fitness.core.ui.ScopeSheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.title
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class AddState(val exercise: Exercise, val days: List<Workout>)

internal class AddToPlanViewModel(id: String, private val plans: PlanRepository, exercises: ExerciseRepository) : ViewModel() {
    private val week = Week.of(LocalDate.now())

    /** Null until it is loaded. */
    val state: StateFlow<AddState?> = combine(plans.plan, flow { emit(exercises.exercise(id)) }) { plan, exercise ->
        exercise?.let { AddState(it, plan.week(week)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun add(day: DayOfWeek, scope: EditScope, onDone: () -> Unit) {
        val exercise = state.value?.exercise ?: return
        viewModelScope.launch {
            plans.update { it.edit(week, mapOf(day to it.workout(week, day).toggle(exercise)), scope) }
            onDone()
        }
    }
}

/** Puts one exercise in a day of this week. */
@Composable
fun AddToPlanRoute(id: String, plans: PlanRepository, exercises: ExerciseRepository, onClose: () -> Unit) {
    val model = viewModel { AddToPlanViewModel(id, plans, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val done = stringResource(R.string.add_done)
    var chosen by rememberSaveable { mutableStateOf<DayOfWeek?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        TitleBar(stringResource(R.string.add_title), onClose)
        val (exercise, days) = state ?: return@Column
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(exercise.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
            for (day in DayOfWeek.entries) {
                val workout = days[day.ordinal]
                if (exercise.id in workout) DayChoice(day, stringResource(R.string.add_already, workout.title()), null)
                else DayChoice(day, workout.title()) { chosen = day }
            }
        }
    }
    chosen?.let { day ->
        ScopeSheet(thisWeek = true, { scope ->
            model.add(day, scope) {
                Toast.makeText(context, done, Toast.LENGTH_SHORT).show()
                onClose()
            }
        }, { chosen = null })
    }
}
