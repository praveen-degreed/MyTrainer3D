package app.fitness.core.model

import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class WorkSet(val weight: Double? = null, val amount: Int, val done: Boolean = false)

@Serializable
data class SessionExercise(val exercise: String, val goal: Goal, val rest: Int, val sets: List<WorkSet>) {
    val isDone get() = sets.all { it.done }
    /** Index of the first set that is not done, or null. */
    val nextSet get() = sets.indexOfFirst { !it.done }.takeIf { it >= 0 }
}

/** A countdown to [endsAt]. It is a rest, or with [work] the time to do a set of the exercise at that index. */
@Serializable
data class SetTimer(val endsAt: Long, val seconds: Int, val work: Int? = null)

/** So long after the last set nobody is resting any more: one hour. */
private const val BUSY = 60 * 60 * 1000L

/** The workout that is going on. It is saved after every change, so it survives when Android closes the app. Times are in milliseconds. */
@Serializable
data class Session(
    val name: String, val day: Long, val startedAt: Long, val exercises: List<SessionExercise>,
    val current: Int = 0, val timer: SetTimer? = null, val lastSetAt: Long? = null,
) {
    val exercise get() = exercises[current]
    val isLast get() = current == exercises.lastIndex
    val setsLeft get() = exercises.sumOf { item -> item.sets.count { !it.done } }
    val hasDone get() = exercises.any { item -> item.sets.any { it.done } }

    /** False when the user seems to have forgotten to finish it. */
    fun isBusy(now: Long) = now - (lastSetAt ?: startedAt) < BUSY

    fun goTo(index: Int) = copy(current = index)

    /** The next sets usually have the same weight, so those that had the old weight change too. */
    fun setWeight(set: Int, weight: Double?): Session {
        val old = exercise.sets[set].weight
        return sets { i, it -> if (i == set || i > set && !it.done && it.weight == old) it.copy(weight = weight) else it }
    }

    fun setAmount(set: Int, amount: Int) = sets { i, it -> if (i == set) it.copy(amount = amount) else it }

    fun addSet() = edit(current) { it.copy(sets = it.sets + it.sets.last().copy(done = false)) }

    /** Marks a set as done or not done. A rest starts after a done set, unless it was the last one of the workout. */
    fun tick(set: Int, now: Long, index: Int = current): Session {
        val item = exercises[index]
        val done = !item.sets[set].done
        val next = edit(index) { it.copy(sets = it.sets.mapIndexed { i, s -> if (i == set) s.copy(done = done) else s }) }
        return if (done) next.copy(lastSetAt = now, timer = SetTimer(now + item.rest * 1000L, item.rest).takeIf { item.rest > 0 && next.setsLeft > 0 })
        else next.copy(timer = timer?.takeIf { it.work != null })
    }

    /** Counts down the next set of an exercise that is measured in time. */
    fun startSetTimer(now: Long): Session {
        val set = exercise.sets[exercise.nextSet ?: return this]
        val seconds = if (exercise.goal.unit == Goal.Unit.Minutes) set.amount * 60 else set.amount
        return copy(timer = SetTimer(now + seconds * 1000L, seconds, current))
    }

    fun changeTimer(seconds: Int, now: Long): Session {
        val old = timer ?: return this
        val endsAt = old.endsAt + seconds * 1000L
        return copy(timer = if (endsAt <= now) null else old.copy(endsAt = endsAt, seconds = old.seconds + seconds))
    }

    fun stopTimer() = copy(timer = null)

    /** [ended] ran out. Its set is done, except when the other side still has to follow. Nothing happens when another timer took its place. */
    fun timerEnded(ended: SetTimer, now: Long): Session {
        if (timer != ended) return this
        val item = ended.work?.let { exercises[it] }
        val set = item?.nextSet?.takeIf { !item.goal.eachSide } ?: return stopTimer()
        return stopTimer().tick(set, now, ended.work)
    }

    /** Puts [new] in the place of the current exercise, for this workout only. Sets that are done do not carry over. */
    fun swap(new: Exercise, history: History): Session {
        val old = exercise
        val planned = PlannedExercise(old.exercise, old.sets.size, old.goal, old.rest).swapFor(new)
        return edit(current) { planned.begin(history) }.copy(timer = timer?.takeIf { it.work != current })
    }

    /** What was done, or null when no set is done. The time runs to the last set, in case the user forgot to finish. */
    fun finish(): FinishedWorkout? {
        val done = exercises.mapNotNull { item ->
            val sets = item.sets.filter { it.done }.map { DoneSet(it.weight, it.amount) }
            if (sets.isEmpty()) null else DoneExercise(item.exercise, item.goal.unit, sets)
        }
        return if (done.isEmpty()) null else FinishedWorkout(name, day, startedAt, ((lastSetAt ?: startedAt) - startedAt) / 1000, done)
    }

    private fun sets(change: (Int, WorkSet) -> WorkSet) = edit(current) { it.copy(sets = it.sets.mapIndexed(change)) }
    private fun edit(index: Int, change: (SessionExercise) -> SessionExercise) =
        copy(exercises = exercises.mapIndexed { i, it -> if (i == index) change(it) else it })
}

fun Workout.begin(history: History, date: LocalDate, now: Long) = Session(name, date.toEpochDay(), now, exercises.map { it.begin(history) })

/** Starts with the weight and the amount of last time. */
private fun PlannedExercise.begin(history: History): SessionExercise {
    val last = history.lastTime(exercise)?.takeIf { it.unit == goal.unit }?.sets.orEmpty()
    return SessionExercise(exercise, goal, rest, List(sets) { i ->
        val before = last.getOrNull(i) ?: last.lastOrNull()
        WorkSet(before?.weight, before?.amount ?: goal.min)
    })
}

private val Weights = setOf(
    "Dumbbell", "Barbell", "Machine", "Cable Machine", "Kettlebell", "Weight Plate", "Landmine", "Medicine Ball", "Backpack", "Sled", "Wrist Roller",
)

/** True when it makes sense to write down kg. Unknown equipment counts as weights. */
val Exercise.hasWeight get() = group != MuscleGroup.Cardio && "Bodyweight" !in equipment && (equipment.isEmpty() || equipment.any { it in Weights })
