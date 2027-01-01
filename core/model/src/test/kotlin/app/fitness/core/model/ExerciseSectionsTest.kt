package app.fitness.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseSectionsTest {
    private val bench = exercise("bench", "Barbell Bench Press", "Chest", Level.Intermediate, "Barbell")
    private val pushUp = exercise("push-up", "Push Up", "Chest", Level.Beginner, "Bodyweight")
    private val row = exercise("row", "Seated Row", "Lats", null, "Cable Machine")
    private val bike = exercise("bike", "Air Bike", "Quads", Level.Beginner, "Machine", "Cardio")
    private val all = listOf(row, bike, bench, pushUp)

    @Test
    fun `muscle groups come in body order with cardio last`() {
        assertEquals(listOf("Chest" to listOf(bench, pushUp), "Back" to listOf(row), "Cardio" to listOf(bike)), all.by(GroupBy.Muscle))
    }

    @Test
    fun `levels go from easy to hard and a missing level is last`() {
        assertEquals(listOf("Beginner", "Intermediate", null), all.by(GroupBy.Level).map { it.first })
    }

    @Test
    fun `saved shows only saved exercises`() {
        assertEquals(listOf("Saved" to listOf(row)), all.by(GroupBy.Saved, setOf("row")))
        assertEquals(emptyList<Any>(), all.by(GroupBy.Saved))
    }

    @Test
    fun `search finds words in any order, muscles and joined names`() {
        assertTrue(bench.matches("press barb"))
        assertTrue(row.matches("back"))
        assertTrue(pushUp.matches("pushup"))
        assertTrue(pushUp.matches("  "))
        assertFalse(bench.matches("squat"))
        assertFalse("a word must match from its start", bench.matches("ell"))
    }

    private fun List<Exercise>.by(by: GroupBy, saved: Set<String> = emptySet()) = sections(by, saved).map { it.key to it.exercises }

    private fun exercise(id: String, name: String, muscle: String, level: Level?, equipment: String, movement: String? = null) =
        Exercise(id, name, 1, 30, level, listOf(equipment), movement, listOf(Exercise.Muscle(muscle, 1f)), emptyList(), emptyList())
}
