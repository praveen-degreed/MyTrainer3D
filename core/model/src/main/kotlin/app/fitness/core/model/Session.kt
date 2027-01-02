package app.fitness.core.model

import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class WorkSet(val weight: Double? = null, val amount: Int, val done: Boolean = false)

/** [advice] tells why it starts with these numbers. It goes away when the user chooses others. */
@Serializable
data class SessionExercise(val exercise: String, val goal: Goal, val rest: Int, val sets: List<WorkSet>, val advice: Advice? = null) {
    val isDone get() = sets.all { it.done }
    /** Index of the first set that is not done, or null. */
    val nextSet get() = sets.indexOfFirst { !it.done }.takeIf { it >= 0 }
}

/** A countdown to [endsAt]. It is a rest, or with [work] the time to do a set of the exercise at that index. */
@Serializable
data class SetTimer(val endsAt: Long, val seconds: Int, val work: Int? = null)

/** Where a set is: the index of its exercise and its own. */
@Serializable
data class SetPlace(val exercise: Int, val set: Int)

/** More weight than ever before. */
data class NewBest(val exercise: String, val weight: Double)

/** So long after the last set nobody is resting any more: one hour. */
private const val BUSY = 60 * 60 * 1000L

/** The workout that is going on. It is saved after every change, so it survives when Android closes the app. Times are in milliseconds. [free] has no plan: the user adds one exercise after the other. */
@Serializable
data class Session(
    val name: String, val day: Long, val startedAt: Long, val exercises: List<SessionExercise>,
    val current: Int = 0, val timer: SetTimer? = null, val lastSetAt: Long? = null,
    val free: Boolean = false, val lastSet: SetPlace? = null,
) {
    val exercise get() = exercises[current]
    val setsLeft get() = exercises.sumOf { item -> item.sets.count { !it.done } }
    val hasDone get() = exercises.any { item -> item.sets.any { it.done } }

    /** False when the user seems to have forgotten to finish it. */
    fun isBusy(now: Long) = now - (lastSetAt ?: startedAt) < BUSY

    fun goTo(index: Int) = copy(current = index)

    /** The next sets usually have the same weight, so those that had the old weight change too. */
    fun setWeight(set: Int, weight: Double?): Session {
        val old = exercise.sets[set].weight
        return ownChoice().sets { i, it -> if (i == set || i > set && !it.done && it.weight == old) it.copy(weight = weight) else it }
    }

    fun setAmount(set: Int, amount: Int) = ownChoice().sets { i, it -> if (i == set) it.copy(amount = amount) else it }

    fun addSet() = edit(current) { it.copy(sets = it.sets + it.sets.last().copy(done = false)) }

    /** Adds [new] at the end and goes to it. */
    fun add(new: Exercise, history: History) = copy(exercises = exercises + new.planned().begin(history), current = exercises.size, timer = null)

    /** Marks a set as done or not done. A rest starts after a done set, unless it was the last one of the workout. After the last set of an exercise the next one comes. */
    fun tick(set: Int, now: Long, index: Int = current): Session {
        val item = exercises[index]
        val done = !item.sets[set].done
        val next = edit(index) { it.copy(sets = it.sets.mapIndexed { i, s -> if (i == set) s.copy(done = done) else s }) }
        return if (done) next.copy(
            lastSetAt = now, timer = SetTimer(now + item.rest * 1000L, item.rest).takeIf { item.rest > 0 && next.setsLeft > 0 },
            current = if (index == current) next.nextExercise() else current, lastSet = SetPlace(index, set),
        )
        else next.copy(timer = timer?.takeIf { it.work != null })
    }

    /** Takes back the set that was done last, and goes there. */
    fun undoLastSet(now: Long): Session {
        val (index, set) = lastSet ?: return this
        return tick(set, now, index).copy(current = index, lastSet = null)
    }

    /** The weight of the set that was done last, when it beats every one before it. The first time is not a record. */
    fun newBest(history: History): NewBest? {
        val (index, set) = lastSet ?: return null
        val item = exercises[index]
        val weight = item.sets[set].weight ?: return null
        val before = history.bestWeight(item.exercise) ?: return null
        val today = item.sets.filterIndexed { i, it -> i != set && it.done }.mapNotNull { it.weight }.maxOrNull() ?: 0.0
        return if (weight > maxOf(before, today)) NewBest(item.exercise, weight) else null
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

    /** Puts [new] in the place of the current exercise, for this workout only. Sets that are done stay with the old exercise, and [new] gets the ones that are left. */
    fun swap(new: Exercise, history: History): Session {
        val old = exercise
        val done = old.sets.filter { it.done }
        val left = (old.sets.size - done.size).takeIf { it > 0 } ?: old.sets.size
        val next = PlannedExercise(old.exercise, left, old.goal, old.rest).swapFor(new).begin(history)
        val kept = if (done.isEmpty()) emptyList() else listOf(old.copy(sets = done))
        fun moved(index: Int) = if (index > current) index + kept.size else index
        return copy(
            exercises = exercises.take(current) + kept + next + exercises.drop(current + 1), current = current + kept.size,
            timer = timer?.takeIf { it.work != current }?.let { it.copy(work = it.work?.let(::moved)) },
            lastSet = lastSet?.let { if (it.exercise == current) it.copy(set = old.sets.take(it.set).count { set -> set.done }) else it.copy(exercise = moved(it.exercise)) },
        )
    }

    /** What was done, or null when no set is done. The time runs to the last set, in case the user forgot to finish. */
    fun finish(): FinishedWorkout? {
        val done = exercises.mapNotNull { item ->
            val sets = item.sets.filter { it.done }.map { DoneSet(it.weight, it.amount) }
            if (sets.isEmpty()) null else DoneExercise(item.exercise, item.goal.unit, sets, item.goal, item.sets.size - sets.size)
        }
        return if (done.isEmpty()) null else FinishedWorkout(name, day, startedAt, ((lastSetAt ?: startedAt) - startedAt) / 1000, done)
    }

    /** The next one with sets to do. Those that were passed over come at the end. */
    private fun nextExercise() = (listOf(current) + (current + 1..exercises.lastIndex) + (0 until current)).find { !exercises[it].isDone } ?: current

    private fun ownChoice() = edit(current) { it.copy(advice = null) }
    private fun sets(change: (Int, WorkSet) -> WorkSet) = edit(current) { it.copy(sets = it.sets.mapIndexed(change)) }
    private fun edit(index: Int, change: (SessionExercise) -> SessionExercise) =
        copy(exercises = exercises.mapIndexed { i, it -> if (i == index) change(it) else it })
}

fun Workout.begin(history: History, date: LocalDate, now: Long, free: Boolean = false) =
    Session(name, date.toEpochDay(), now, exercises.map { it.begin(history) }, free = free)

private fun PlannedExercise.begin(history: History): SessionExercise {
    val next = next(history.lastTime(exercise))
    return SessionExercise(exercise, goal, rest, next.sets, next.advice)
}

private val Weights = setOf(
    "Dumbbell", "Barbell", "Machine", "Cable Machine", "Kettlebell", "Weight Plate", "Landmine", "Medicine Ball", "Backpack", "Sled", "Wrist Roller",
)

/** True when it makes sense to write down kg. Unknown equipment counts as weights. */
val Exercise.hasWeight get() = group != MuscleGroup.Cardio && "Bodyweight" !in equipment && (equipment.isEmpty() || equipment.any { it in Weights })
