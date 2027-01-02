package app.fitness.core.data

import app.fitness.core.model.Goal
import app.fitness.core.model.PlannedExercise
import app.fitness.core.model.Workout
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WorkoutRepositoryTest {
    @get:Rule
    val files = TemporaryFolder()
    private val scope = CoroutineScope(Dispatchers.Default)
    private val sessionFile get() = files.root.resolve("session.json")
    private val workout = Workout("Chest", listOf(PlannedExercise("bench", 2, Goal(8), 90)))

    @Test
    fun `a workout is saved while it goes on and moves to the history at the end`() = runBlocking {
        val workouts = WorkoutRepository(sessionFile, files.root.resolve("history.json"), scope)
        workouts.start(workout)
        assertNull("nothing is done yet", workouts.finish())
        workouts.change { it.setWeight(0, 42.5).tick(0, 1) }
        withTimeout(5_000) { while (!sessionFile.exists() || "42.5" !in sessionFile.readText()) delay(10) }

        workouts.start(Workout("Other", workout.exercises))
        assertEquals("the first one goes on", "Chest", workouts.session.first()?.name)

        val done = workouts.finish()
        assertNotNull(done)
        assertNull(workouts.session.first())
        assertEquals(listOf(done), workouts.history.first().workouts)
        workouts.delete(done!!.startedAt)
        assertEquals(0, workouts.history.first().workouts.size)
        scope.cancel()
    }

    @Test
    fun `past workouts of one day have their own keys and can be corrected`() = runBlocking {
        val workouts = WorkoutRepository(sessionFile, files.root.resolve("history.json"), scope)
        val day = LocalDate.of(2026, 12, 30)
        val first = workouts.addPast(workout, day)
        val second = workouts.addPast(workout, day)
        assertEquals(1L, second - first)
        workouts.changeFinished(first) { it.change(0, 1) { set -> set.copy(weight = 42.5) } }
        val history = workouts.history.first()
        assertEquals(listOf(null, 42.5), history[first]!!.exercises[0].sets.map { it.weight })
        assertEquals(day, history[second]!!.date)
        scope.cancel()
    }
}
