package app.fitness.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the real file that ships in the app. */
class BundledExercisesTest {
    private val assets = File("src/main/assets")
    private val exercises = parseExercises(assets.resolve("exercises.json").readText())

    @Test
    fun `every exercise is complete enough to show`() {
        assertEquals(684, exercises.map { it.id }.toSet().size)
        for (e in exercises) {
            e.group // Fails for a muscle without a group.
            assertTrue(e.id, e.name.isNotBlank() && e.frames > 0 && e.mistakes.isNotEmpty())
            assertTrue("no picture: ${e.id}", assets.resolve("thumbs/${e.id}.webp").exists())
        }
    }
}
