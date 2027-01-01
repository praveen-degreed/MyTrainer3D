package app.fitness.core.data

import app.fitness.core.model.Level
import app.fitness.core.model.planned
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the real file that ships in the app. */
class BundledTemplatesTest {
    private val assets = File("src/main/assets")
    private val exercises = parseExercises(assets.resolve("exercises.json").readText()).associateBy { it.id }
    private val templates = parseTemplates(assets.resolve("templates.json").readText())

    @Test
    fun `there are 12 templates with 7 days each`() {
        assertEquals(listOf(4, 6, 2), Level.entries.map { level -> templates.count { it.level == level } })
        assertEquals(12, templates.map { it.id }.toSet().size)
        for (t in templates) {
            assertEquals(t.name, 7, t.days.size)
            assertTrue(t.name, t.days.all { it.isRest == it.name.isEmpty() } && t.suits.isNotBlank())
        }
    }

    @Test
    fun `every planned exercise exists and is counted the usual way`() {
        for (t in templates) for (item in t.days.flatMap { it.exercises }) {
            val exercise = exercises.getValue(item.exercise)
            assertEquals("${t.name}: ${item.exercise}", exercise.planned().goal.unit, item.goal.unit)
            assertTrue(t.name, item.sets > 0 && item.goal.min in 1..item.goal.max)
            if (t.level == Level.Beginner) assertTrue("${t.name}: ${item.exercise}", exercise.level != Level.Advanced)
        }
    }
}
