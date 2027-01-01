package app.fitness.feature.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.MealRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [weeksAhead] is 0 for this week. */
internal data class PlanState(val today: LocalDate, val weeksAhead: Int, val week: Week, val days: List<Day>, val empty: Boolean, val hasMeals: Boolean) {
    /** [done] is what was really trained on this day. */
    data class Day(val date: LocalDate, val workout: Workout, val changed: Boolean, val done: FinishedWorkout?)
}

internal class PlanViewModel(private val plans: PlanRepository, workouts: WorkoutRepository, food: MealRepository) : ViewModel() {
    private val ahead = MutableStateFlow(0)

    /** Null until it is loaded. The date is read again each time the screen comes back. */
    val state: StateFlow<PlanState?> = combine(
        plans.plan, ahead, flow { emit(LocalDate.now()) }, workouts.history, food.plan,
    ) { plan, ahead, today, history, meals ->
        val week = Week.of(today) + ahead
        val days = DayOfWeek.entries.map { PlanState.Day(week.date(it), plan.workout(week, it), plan.schedule.isChanged(week, it), history.on(week.date(it))) }
        PlanState(today, ahead, week, days, plan.schedule.isEmpty, meals.on)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    fun moveWeek(by: Int) = ahead.update { (it + by).coerceAtLeast(0) }

    fun saveTemplate(name: String) {
        val week = state.value?.week ?: return
        viewModelScope.launch { plans.update { it.saveTemplate(name, week) } }
    }
}
