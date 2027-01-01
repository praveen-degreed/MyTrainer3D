package app.fitness.core.model

enum class Difficulty { Similar, Easier, Harder }

/** Other words people use in a workout's name. */
private val GroupWords = mapOf(
    "tricep" to MuscleGroup.Arms, "bicep" to MuscleGroup.Arms, "push" to MuscleGroup.Chest, "pull" to MuscleGroup.Back,
    "lower" to MuscleGroup.Legs, "leg" to MuscleGroup.Legs, "shoulder" to MuscleGroup.Shoulders, "abs" to MuscleGroup.Core,
)

/** All exercises. Those for the same main muscles as [workout] come first, then the rest of its muscle groups. */
fun List<Exercise>.suggestedFor(workout: Workout): List<Exercise> {
    val name = workout.name.lowercase()
    val planned = filter { it.id in workout && it.group != MuscleGroup.Cardio }
    val muscles = planned.map { it.mainMuscle }
    val groups = planned.map { it.group } + GroupWords.filterKeys { it in name }.values +
        MuscleGroup.entries.filter { it.name.lowercase() in name }
    return sortedBy {
        when {
            it.group == MuscleGroup.Cardio -> 2
            it.mainMuscle in muscles -> 0
            it.group in groups -> 1
            else -> 2
        }
    }
}

/** Exercises of the same muscle group as [current], the closest first. */
fun List<Exercise>.alternativesTo(current: Exercise, difficulty: Difficulty): List<Exercise> {
    fun closeness(it: Exercise) =
        (if (it.mainMuscle == current.mainMuscle) 4 else 0) + (if (it.movement == current.movement) 2 else 0) + (if (it.level == current.level) 1 else 0)
    return filter { it.id != current.id && it.group == current.group && it.isA(difficulty, current.level) }.sortedByDescending(::closeness)
}

/** The choices that make sense: nothing is easier than beginner, and a missing level cannot be compared. */
fun Exercise.difficulties() = Difficulty.entries.filter {
    it == Difficulty.Similar || level != null && level != if (it == Difficulty.Easier) Level.Beginner else Level.Advanced
}

private val Exercise.mainMuscle get() = trainedMuscles.first().name

private fun Exercise.isA(difficulty: Difficulty, than: Level?) = when (difficulty) {
    Difficulty.Similar -> true
    Difficulty.Easier -> level != null && than != null && level < than
    Difficulty.Harder -> level != null && than != null && level > than
}
