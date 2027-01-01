package app.fitness.core.model

internal fun exercise(id: String, name: String, muscle: String, level: Level?, equipment: String = "Machine", movement: String? = null) =
    Exercise(id, name, 1, 30, level, listOf(equipment), movement, listOf(Exercise.Muscle(muscle, 1f)), emptyList(), emptyList())
