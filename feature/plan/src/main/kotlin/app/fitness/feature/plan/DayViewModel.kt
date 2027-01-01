package app.fitness.feature.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Difficulty
import app.fitness.core.model.EditScope
import app.fitness.core.model.Exercise
import app.fitness.core.model.Level
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.PlannedExercise
import app.fitness.core.model.Week
import app.fitness.core.model.Workout
import app.fitness.core.model.alternativesTo
import app.fitness.core.model.copying
import app.fitness.core.model.difficulties
import app.fitness.core.model.matches
import app.fitness.core.model.moving
import app.fitness.core.model.suggestedFor
import app.fitness.core.model.swapFor
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [saved] is the day before editing. [training] is true while a workout is going on. [pending] waits for the user to choose the weeks. */
internal data class DayState(
    val date: LocalDate, val thisWeek: Boolean, val saved: Workout, val draft: Workout, val week: List<Workout>,
    val exercises: Map<String, Exercise>, val pending: Map<DayOfWeek, Workout>? = null, val picker: Picker? = null,
    val training: Boolean = false,
) {
    val edited get() = draft != saved
}

/** Choosing an exercise: to add, or to take the place of the one at [swap]. */
internal data class Picker(val swap: Int?, val query: String = "", val filter: PickFilter)

internal sealed interface PickFilter {
    data object All : PickFilter
    data object Cardio : PickFilter
    data class OfLevel(val level: Level) : PickFilter
    data class Swap(val difficulty: Difficulty) : PickFilter
}

internal class DayViewModel(date: LocalDate, private val plans: PlanRepository, private val workouts: WorkoutRepository, exercises: ExerciseRepository) : ViewModel() {
    private val week = Week.of(date)
    private val day = date.dayOfWeek
    private val current = MutableStateFlow<DayState?>(null)

    /** Null until it is loaded. */
    val state: StateFlow<DayState?> = current

    /** What the picker shows, in the order to show it. */
    val choices: StateFlow<List<Exercise>> = current.map { it?.choices().orEmpty() }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val plan = plans.plan.first()
            val saved = plan.workout(week, day)
            current.value = DayState(date, week == Week.of(LocalDate.now()), saved, saved, plan.week(week), exercises.exercises().associateBy { it.id })
            workouts.session.collect { session -> update { it.copy(training = session != null) } }
        }
    }

    fun start(onStarted: () -> Unit) {
        val workout = current.value?.saved ?: return
        viewModelScope.launch {
            workouts.start(workout)
            onStarted()
        }
    }

    fun rename(name: String) = edit { it.copy(name = name) }
    fun moveUp(index: Int) = edit { it.moveUp(index) }
    fun remove(index: Int) = edit { it.remove(index) }
    fun change(index: Int, item: PlannedExercise) = edit { it.replace(index, item) }

    fun pick(swap: Int?) = update { it.copy(picker = Picker(swap, filter = if (swap == null) PickFilter.All else PickFilter.Swap(Difficulty.Similar))) }
    fun changePicker(picker: Picker?) = update { it.copy(picker = picker) }

    fun choose(exercise: Exercise) = update {
        val swap = it.picker?.swap
        if (swap == null) it.copy(draft = it.draft.toggle(exercise))
        else it.copy(draft = it.draft.replace(swap, it.draft.exercises[swap].swapFor(exercise)), picker = null)
    }

    fun save() = ask { mapOf(day to it.draft) }
    fun rest() = ask { mapOf(day to Workout()) }
    fun moveTo(to: DayOfWeek) = ask { it.week.moving(it.draft, day, to) }
    fun copyTo(to: DayOfWeek) = ask { copying(it.draft, day, to) }
    fun keepEditing() = update { it.copy(pending = null) }

    fun commit(scope: EditScope, onDone: () -> Unit) {
        val changes = current.value?.pending ?: return
        viewModelScope.launch {
            plans.update { it.edit(week, changes, scope) }
            onDone()
        }
    }

    private fun ask(changes: (DayState) -> Map<DayOfWeek, Workout>) = update { it.copy(pending = changes(it)) }
    private fun edit(change: (Workout) -> Workout) = update { it.copy(draft = change(it.draft)) }
    private fun update(change: (DayState) -> DayState) = current.update { it?.let(change) }

    private fun DayState.choices(): List<Exercise> {
        val picker = picker ?: return emptyList()
        val all = exercises.values.toList()
        val found = when (val filter = picker.filter) {
            PickFilter.All -> all.suggestedFor(saved)
            PickFilter.Cardio -> all.filter { it.group == MuscleGroup.Cardio }
            is PickFilter.OfLevel -> all.suggestedFor(saved).filter { it.level == filter.level }
            is PickFilter.Swap -> swapping?.let { all.alternativesTo(it, filter.difficulty) }.orEmpty().filter { it.id !in draft }
        }
        return found.filter { it.matches(picker.query) }
    }
}

/** The exercise that will be replaced. */
internal val DayState.swapping get() = picker?.swap?.let { exercises[draft.exercises.getOrNull(it)?.exercise] }

internal val DayState.filters: List<PickFilter>
    get() = if (picker?.swap != null) swapping?.difficulties().orEmpty().map { PickFilter.Swap(it) }
    else listOf(PickFilter.All) + Level.entries.map { PickFilter.OfLevel(it) } + PickFilter.Cardio
