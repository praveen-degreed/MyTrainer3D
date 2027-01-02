package app.fitness.core.model

import kotlinx.serialization.Serializable

/** Why an exercise starts with its weight and amount. [by] is how many kg, reps or seconds are added, or how many reps were missed. */
@Serializable
data class Advice(val reason: Reason, val by: Double = 0.0) {
    @Serializable
    enum class Reason { FirstTime, MoreWeight, MoreReps, MoreTime, Missed, Same }

    val isMore get() = reason == Reason.MoreWeight || reason == Reason.MoreReps || reason == Reason.MoreTime
}

/** What to do the next time. */
data class NextTime(val sets: List<WorkSet>, val advice: Advice)

/** Longer than this is no use for a plank or a stretch. */
private const val LONG_HOLD = 60

/** Light weights go up in small steps. */
fun weightStep(weight: Double, up: Boolean = true) = if (if (up) weight < 10 else weight <= 10) 1.0 else 2.5

/**
 * The next step after [last]. With weights: first more reps, up to the top of the goal, and then more weight.
 * Missed reps are tried again with the same weight. Without weights it is always one more rep.
 */
fun PlannedExercise.next(last: DoneExercise?): NextTime {
    if (last == null || last.unit != goal.unit || last.sets.isEmpty()) return NextTime(List(sets) { WorkSet(null, goal.min) }, Advice(Advice.Reason.FirstTime))
    fun next(reason: Advice.Reason, by: Double = 0.0, change: (WorkSet) -> WorkSet = { it }) =
        NextTime(List(sets) { i -> last.set(i).let { change(WorkSet(it.weight, it.amount)) } }, Advice(reason, by))

    val missed = last.sets.sumOf { (goal.min - it.amount).coerceAtLeast(0) }
    val weight = last.bestWeight
    return when {
        goal.unit == Goal.Unit.Minutes -> next(Advice.Reason.Same)
        goal.unit == Goal.Unit.Seconds -> {
            val top = maxOf(goal.max, LONG_HOLD)
            val step = goal.unit.step
            if (last.sets.all { it.amount >= top }) next(Advice.Reason.Same)
            else next(Advice.Reason.MoreTime, step.toDouble()) { it.copy(amount = maxOf(it.amount, minOf(it.amount + step, top))) }
        }
        weight == null -> next(Advice.Reason.MoreReps, 1.0) { it.copy(amount = it.amount + 1) }
        missed > 0 -> next(Advice.Reason.Missed, missed.toDouble()) { it.copy(amount = maxOf(it.amount, goal.min)) }
        last.skipped > 0 -> next(Advice.Reason.Same)
        last.sets.all { it.amount >= goal.max } -> {
            val step = weightStep(weight)
            next(Advice.Reason.MoreWeight, step) { set -> set.copy(weight = set.weight?.plus(step), amount = goal.min) }
        }
        else -> next(Advice.Reason.MoreReps, 1.0) { it.copy(amount = maxOf(it.amount, minOf(it.amount + 1, goal.max))) }
    }
}

/** Null when the goal is not known. */
fun DoneExercise.next(): NextTime? = goal?.let { PlannedExercise(exercise, sets.size, it, 0).next(this) }
