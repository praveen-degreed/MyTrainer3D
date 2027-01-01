package app.fitness.core.model

import java.time.LocalDate
import kotlinx.serialization.Serializable

/** [amount] is counted in the unit of its exercise. [weight] is in kg. */
@Serializable
data class DoneSet(val weight: Double? = null, val amount: Int)

@Serializable
data class DoneExercise(val exercise: String, val unit: Goal.Unit, val sets: List<DoneSet>) {
    val bestWeight get() = sets.mapNotNull { it.weight }.maxOrNull()
}

/** A workout as it was done. Later changes to the plan do not change it. [startedAt] is also its key. */
@Serializable
data class FinishedWorkout(val name: String, val day: Long, val startedAt: Long, val seconds: Long, val exercises: List<DoneExercise>) {
    val date: LocalDate get() = LocalDate.ofEpochDay(day)
    val sets get() = exercises.filter { it.unit != Goal.Unit.Minutes }.sumOf { it.sets.size }
    val cardioMinutes get() = exercises.filter { it.unit == Goal.Unit.Minutes }.sumOf { done -> done.sets.sumOf { it.amount } }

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

    fun lastTime(exercise: String): DoneExercise? = workouts.lastOrNull { it[exercise] != null }?.get(exercise)
    fun lastWorkoutWith(exercise: String) = workouts.lastOrNull { it[exercise] != null }

    /** The exercises of [workout] with more weight than ever before. The first time is not a record. */
    fun newBests(workout: FinishedWorkout): List<DoneExercise> = workout.exercises.filter { done ->
        val before = workouts.filter { it.startedAt < workout.startedAt }.mapNotNull { it[done.exercise]?.bestWeight }.maxOrNull()
        val now = done.bestWeight
        before != null && now != null && now > before
    }

    private operator fun FinishedWorkout.get(exercise: String) = exercises.find { it.exercise == exercise }
}
