package app.fitness.core.model

/** The groups people use in a gym. Cardio is a group of its own, whatever muscle it uses. */
enum class MuscleGroup(vararg val muscles: String) {
    Chest("Chest"),
    Back("Lats", "Upper Back", "Lower Back", "Traps"),
    Shoulders("Front Delts", "Side Delts", "Rear Delts", "Neck"),
    Arms("Biceps", "Triceps", "Forearms"),
    Legs("Quads", "Glutes", "Hamstrings", "Calves", "Adductors", "Abductors", "Tibialis"),
    Core("Core", "Obliques", "Hip Flexors"),
    Cardio,
    ;

    companion object {
        fun of(muscle: String) = entries.first { muscle in it.muscles }
    }
}
