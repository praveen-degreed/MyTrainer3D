package app.fitness.feature.diet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.MealRepository
import app.fitness.core.model.Food
import app.fitness.core.model.MealChart
import app.fitness.core.model.MealPlan
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

internal data class DietState(val today: LocalDate, val plan: MealPlan, val food: Food)

/** Used by the charts, the week and the meals of today. */
internal class DietViewModel(private val meals: MealRepository) : ViewModel() {
    /** Null until it is loaded. The date is read again each time the screen comes back. */
    val state: StateFlow<DietState?> = combine(meals.plan, flow { emit(LocalDate.now() to meals.food()) }) { plan, (today, food) -> DietState(today, plan, food) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    fun use(chart: MealChart, onDone: () -> Unit) = update(onDone) { it.use(chart, LocalDate.now()) }

    fun show(on: Boolean, onDone: () -> Unit) = update(onDone) { it.copy(on = on) }

    private fun update(onDone: () -> Unit, change: (MealPlan) -> MealPlan) {
        viewModelScope.launch {
            meals.update(change)
            onDone()
        }
    }
}
