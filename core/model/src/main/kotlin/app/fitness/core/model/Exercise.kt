package app.fitness.core.model

import kotlinx.serialization.Serializable

/** One entry of the bundled `exercises.json`. [id] is also the key in saved data, so it never changes. */
@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val frames: Int,
    val fps: Int,
    /** Null when the source has no level. It is shown as "not set", never guessed. */
    val level: Level?,
    val equipment: List<String>,
    val movement: String?,
    /** In the order of the 3D clip, where a muscle can appear twice. Show [trainedMuscles] to people. */
    val muscles: List<Muscle>,
    val mistakes: List<Mistake>,
    val steps: List<String>,
) {
    /** The hardest working muscle has a [share] of 1. */
    @Serializable
    data class Muscle(val name: String, val share: Float)

    @Serializable
    data class Mistake(val id: String, val region: String, val label: String)

    /** Each muscle once, the hardest working first. */
    val trainedMuscles: List<Muscle>
        get() = muscles.sortedByDescending { it.share }.distinctBy { it.name }

    val group: MuscleGroup
        get() = if (movement == "Cardio") MuscleGroup.Cardio else MuscleGroup.of(trainedMuscles.first().name)
}

@Serializable
enum class Level { Beginner, Intermediate, Advanced }

enum class Body { Male, Female }
