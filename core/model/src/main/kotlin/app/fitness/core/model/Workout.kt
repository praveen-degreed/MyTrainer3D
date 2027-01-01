package app.fitness.core.model

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

/** How much to do in one set. [min] and [max] are equal when there is no range. */
@Serializable
data class Goal(val min: Int, val max: Int = min, val unit: Unit = Unit.Reps, val eachSide: Boolean = false) {
    @Serializable
    enum class Unit(val step: Int) { Reps(1), Seconds(5), Minutes(5) }

    /** One step more or less. A range keeps its width. Null when it cannot go lower. */
    fun step(up: Boolean): Goal? {
        val change = if (up) unit.step else -unit.step
        return if (min + change < 1) null else copy(min = min + change, max = max + change)
    }
}

@Serializable
data class PlannedExercise(val exercise: String, val sets: Int, val goal: Goal, val rest: Int) {
    val isCardio get() = goal.unit == Goal.Unit.Minutes
}

/** What to do on one day. Without exercises it is a rest day. */
@Serializable
data class Workout(val name: String = "", val exercises: List<PlannedExercise> = emptyList()) {
    val isRest get() = exercises.isEmpty()
    val sets get() = exercises.filter { !it.isCardio }.sumOf { it.sets }
    val cardioMinutes get() = exercises.filter { it.isCardio }.sumOf { it.sets * it.goal.max }

    /** A rough guide, to the nearest 5: a 5 minute warm-up, and 45 seconds for a set or for each side of it. */
    val minutes: Int
        get() {
            val seconds = exercises.filter { !it.isCardio }.sumOf { it.sets * ((if (it.goal.eachSide) 90 else 45) + it.rest) }
            return ((5 + cardioMinutes + seconds / 60.0) / 5).roundToInt() * 5
        }

    operator fun contains(exerciseId: String) = exercises.any { it.exercise == exerciseId }

    /** Adds it with the usual sets, or takes it out. */
    fun toggle(exercise: Exercise) =
        copy(exercises = if (exercise.id in this) exercises.filter { it.exercise != exercise.id } else exercises + exercise.planned())

    fun replace(index: Int, item: PlannedExercise) = copy(exercises = exercises.mapIndexed { i, old -> if (i == index) item else old })
    fun remove(index: Int) = copy(exercises = exercises.filterIndexed { i, _ -> i != index })
    fun moveUp(index: Int) = copy(exercises = exercises.toMutableList().apply { add(index - 1, removeAt(index)) })
}

private val Hold = Regex("""\b(plank|wall sit|dead hang|towel hang|l-sit|(support|isometric|body|flexion|prying) hold)\b""", RegexOption.IGNORE_CASE)

/** The usual sets for an exercise that is new in a plan. */
fun Exercise.planned() = when {
    group == MuscleGroup.Cardio -> PlannedExercise(id, 1, Goal(20, unit = Goal.Unit.Minutes), 0)
    movement == "Stretch" || Hold.containsMatchIn(name) && "Raise" !in name -> PlannedExercise(id, 3, Goal(30, unit = Goal.Unit.Seconds), 60)
    else -> PlannedExercise(id, 3, Goal(10), 60)
}

/** Puts [exercise] in the place of this one. The sets stay. The goal stays too when it is counted the same way. */
fun PlannedExercise.swapFor(exercise: Exercise): PlannedExercise {
    val usual = exercise.planned()
    return if (usual.goal.unit == goal.unit) copy(exercise = exercise.id) else usual
}
