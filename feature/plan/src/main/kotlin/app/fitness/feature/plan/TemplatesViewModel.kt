package app.fitness.feature.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.model.Exercise
import app.fitness.core.model.Plan
import app.fitness.core.model.Week
import app.fitness.core.model.WorkoutTemplate
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The user's own come first, then the ready-made ones from easy to hard. */
internal data class TemplatesState(val templates: List<WorkoutTemplate>, val exercises: Map<String, Exercise>)

/** Used by the list and by the page of one template. */
internal class TemplatesViewModel(private val plans: PlanRepository, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. */
    val state: StateFlow<TemplatesState?> =
        combine(plans.plan, flow { emit(plans.readyMadeTemplates() to exercises.exercises().associateBy { it.id }) }) { plan, (readyMade, known) ->
            TemplatesState(plan.templates + readyMade, known)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun use(template: WorkoutTemplate, nextWeek: Boolean, onDone: () -> Unit) = update(onDone) {
        val today = LocalDate.now()
        it.use(template, if (nextWeek) (Week.of(today) + 1).date(DayOfWeek.MONDAY) else today)
    }

    fun delete(id: String, onDone: () -> Unit) = update(onDone) { it.deleteTemplate(id) }

    private fun update(onDone: () -> Unit, change: (Plan) -> Plan) {
        viewModelScope.launch {
            plans.update(change)
            onDone()
        }
    }
}
