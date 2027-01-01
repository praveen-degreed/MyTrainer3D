package app.fitness.core.model

enum class GroupBy { Muscle, Equipment, Level, Movement, Saved }

/** [key] is null for exercises where the source has no value. */
data class ExerciseSection(val key: String?, val exercises: List<Exercise>)

/** Groups exercises, keeping their order inside each section. An exercise appears once, under its main value. */
fun List<Exercise>.sections(by: GroupBy, saved: Set<String>): List<ExerciseSection> {
    val order: List<String>? = when (by) {
        GroupBy.Muscle -> MuscleGroup.entries.map { it.name }
        GroupBy.Level -> Level.entries.map { it.name }
        else -> null
    }
    val shown = if (by == GroupBy.Saved) filter { it.id in saved } else this
    return shown
        .groupBy {
            when (by) {
                GroupBy.Muscle -> it.group.name
                GroupBy.Equipment -> it.equipment.firstOrNull()
                GroupBy.Level -> it.level?.name
                GroupBy.Movement -> it.movement
                GroupBy.Saved -> GroupBy.Saved.name
            }
        }
        .map { (key, exercises) -> ExerciseSection(key, exercises) }
        .sortedWith(compareBy({ it.key == null }, { order?.indexOf(it.key) ?: 0 }, { it.key }))
}

/** True when every word of [query] starts a word of the name, muscles or equipment. "pushup" also finds "Push Up". */
fun Exercise.matches(query: String): Boolean {
    val wanted = query.words()
    if (wanted.isEmpty()) return true
    val known = (listOf(name, group.name) + muscles.map { it.name } + equipment).flatMap { it.words() }
    val joined = wanted.joinToString("")
    val title = name.words()
    return wanted.all { word -> known.any { it.startsWith(word) } } ||
        title.indices.any { title.drop(it).joinToString("").startsWith(joined) }
}

private fun String.words() = lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
