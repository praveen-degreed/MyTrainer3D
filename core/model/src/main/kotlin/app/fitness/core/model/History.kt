package app.fitness.core.model

import java.time.LocalDate
import kotlinx.serialization.Serializable

/** [amount] is counted in the unit of its exercise. [weight] is in kg. */
@Serializable
data class DoneSet(val weight: Double? = null, val amount: Int)

/** [goal] and how many sets were [skipped] tell how it went. Workouts from before version 0.10 have no goal. */
@Serializable
data class DoneExercise(val exercise: String, val unit: Goal.Unit, val sets: List<DoneSet>, val goal: Goal? = null, val skipped: Int = 0) {
    /** The set at this index, or the last one when there were fewer. */
    fun set(index: Int) = sets.getOrNull(index) ?: sets.last()

    val bestWeight get() = sets.mapNotNull { it.weight }.maxOrNull()
}

/** A workout as it was done. Later changes to the plan do not change it. [startedAt] is also its key. */
@Serializable
data class FinishedWorkout(val name: String, val day: Long, val startedAt: Long, val seconds: Long, val exercises: List<DoneExercise>) {
    val date: LocalDate get() = LocalDate.ofEpochDay(day)
    val sets get() = exercises.filter { it.unit != Goal.Unit.Minutes }.sumOf { it.sets.size }
    val cardioMinutes get() = exercises.filter { it.unit == Goal.Unit.Minutes }.sumOf { done -> done.sets.sumOf { it.amount } }

    /** Corrects one set. */
    fun change(exercise: Int, set: Int, change: (DoneSet) -> DoneSet) = copy(exercises = exercises.mapIndexed { i, done ->
        if (i == exercise) done.copy(sets = done.sets.mapIndexed { j, it -> if (j == set) change(it) else it }) else done
    })

    /** Weight times repetitions, in kg. */
    val lifted get() = exercises.filter { it.unit == Goal.Unit.Reps }.sumOf { done -> done.sets.sumOf { (it.weight ?: 0.0) * it.amount } }
}

/** Every finished workout, oldest first. */
@Serializable
data class History(val workouts: List<FinishedWorkout> = emptyList()) {
    /** Adding the same workout again replaces it. */
    fun add(workout: FinishedWorkout) = History((remove(workout.startedAt).workouts + workout).sortedBy { it.startedAt })
    fun remove(startedAt: Long) = History(workouts.filter { it.startedAt != startedAt })

    operator fun get(startedAt: Long) = workouts.find { it.startedAt == startedAt }
    fun on(date: LocalDate) = workouts.lastOrNull { it.day == date.toEpochDay() }

    /** What was started before this time. */
    fun before(time: Long) = History(workouts.filter { it.startedAt < time })

    fun lastTime(exercise: String): DoneExercise? = workouts.lastOrNull { it[exercise] != null }?.get(exercise)
    fun lastWorkoutWith(exercise: String) = workouts.lastOrNull { it[exercise] != null }

    fun bestWeight(exercise: String) = workouts.mapNotNull { it[exercise]?.bestWeight }.maxOrNull()

    /** The exercises of [workout] with more weight than ever before. The first time is not a record. */
    fun newBests(workout: FinishedWorkout): List<DoneExercise> = workout.exercises.filter { done ->
        val before = before(workout.startedAt).bestWeight(done.exercise)
        val now = done.bestWeight
        before != null && now != null && now > before
    }

    private operator fun FinishedWorkout.get(exercise: String) = exercises.find { it.exercise == exercise }
}

/** A workout that the user did not write down at the time: every set done, with the weights of the time before. */
fun Workout.past(history: History, date: LocalDate, startedAt: Long): FinishedWorkout {
    val before = history.before(startedAt)
    return FinishedWorkout(name, date.toEpochDay(), startedAt, minutes * 60L, exercises.map { item ->
        val last = before.lastTime(item.exercise)?.takeIf { it.unit == item.goal.unit }
        DoneExercise(item.exercise, item.goal.unit, List(item.sets) { last?.set(it) ?: DoneSet(null, item.goal.min) }, item.goal)
    })
}
