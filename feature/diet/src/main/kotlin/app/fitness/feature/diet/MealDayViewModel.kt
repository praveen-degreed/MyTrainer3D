package app.fitness.feature.diet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.MealRepository
import app.fitness.core.model.DayMeals
import app.fitness.core.model.Dish
import app.fitness.core.model.EditScope
import app.fitness.core.model.Food
import app.fitness.core.model.FoodKind
import app.fitness.core.model.Meal
import app.fitness.core.model.MealPlan
import app.fitness.core.model.MealSlot
import app.fitness.core.model.Region
import app.fitness.core.model.Week
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

/** [saved] is the day before editing. [pending] waits for the user to choose the weeks. */
internal data class MealDayState(
    val date: LocalDate, val thisWeek: Boolean, val plan: MealPlan, val food: Food, val saved: DayMeals, val draft: DayMeals = saved,
    val picker: MealPicker? = null, val pending: Map<DayOfWeek, DayMeals>? = null,
) {
    val edited get() = draft != saved
    val choices: List<Dish>
        get() = picker?.run { food.choices(slot, if (anyFood) FoodKind.NonVegetarian else plan.kind, region, query) }.orEmpty()
}

/** Choosing the meal for [slot]. */
internal data class MealPicker(val slot: MealSlot, val query: String = "", val region: Region = Region.All, val anyFood: Boolean = false)

internal class MealDayViewModel(date: LocalDate, private val meals: MealRepository) : ViewModel() {
    private val week = Week.of(date)
    private val day = date.dayOfWeek
    private val current = MutableStateFlow<MealDayState?>(null)

    /** Null until it is loaded. */
    val state: StateFlow<MealDayState?> = current

    init {
        viewModelScope.launch {
            val plan = meals.plan.first()
            current.value = MealDayState(date, week == Week.of(LocalDate.now()), plan, meals.food(), plan.day(date))
        }
    }

    fun pick(picker: MealPicker?) = update { it.copy(picker = picker) }

    /** Null leaves the meal empty. */
    fun choose(meal: Meal?) = update { it.copy(draft = it.draft.with(it.picker!!.slot, meal), picker = null) }

    fun save() = update { it.copy(pending = mapOf(day to it.draft)) }
    fun copyTo(to: DayOfWeek) = update { it.copy(pending = mapOf(day to it.draft, to to it.draft)) }
    fun keepEditing() = update { it.copy(pending = null) }

    fun commit(scope: EditScope, onDone: () -> Unit) {
        val changes = current.value?.pending ?: return
        viewModelScope.launch {
            meals.update { it.edit(week, changes, scope) }
            onDone()
        }
    }

    private fun update(change: (MealDayState) -> MealDayState) = current.update { it?.let(change) }
}
