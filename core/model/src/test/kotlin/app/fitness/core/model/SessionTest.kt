package app.fitness.core.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTest {
    private val day = LocalDate.of(2027, 1, 4)
    private val workout = Workout("Chest", listOf(
        PlannedExercise("bench", 3, Goal(8, 12), 90),
        PlannedExercise("plank", 2, Goal(30, unit = Goal.Unit.Seconds), 60),
        PlannedExercise("walk", 1, Goal(20, unit = Goal.Unit.Minutes), 0),
    ))
    private val new = workout.begin(History(), day, 1_000)

    private fun finished(at: Long, vararg sets: DoneSet) =
        FinishedWorkout("Chest", day.toEpochDay(), at, 60, listOf(DoneExercise("bench", Goal.Unit.Reps, sets.toList())))

    @Test
    fun `the first time starts at the goal without a weight`() {
        assertEquals(List(3) { WorkSet(null, 8) }, new.exercise.sets)
        assertEquals(listOf(WorkSet(null, 20)), new.exercises[2].sets)
    }

    @Test
    fun `starts with what was done last time`() {
        val history = History().add(finished(1, DoneSet(30.0, 8))).add(finished(2, DoneSet(40.0, 10), DoneSet(42.5, 8)))
        assertEquals(listOf(WorkSet(40.0, 10), WorkSet(42.5, 8), WorkSet(42.5, 8)), workout.begin(history, day, 3).exercise.sets)
    }

    @Test
    fun `a new weight goes on to the next sets that are not done`() {
        val changed = new.setWeight(0, 40.0)
        assertEquals(listOf(40.0, 40.0, 40.0), changed.exercise.sets.map { it.weight })
        assertEquals(listOf(40.0, 45.0, 45.0), changed.tick(0, 0).setWeight(1, 45.0).exercise.sets.map { it.weight })
        assertEquals("an own weight stays", listOf(50.0, 40.0, 60.0), changed.setWeight(2, 60.0).setWeight(0, 50.0).setWeight(1, 40.0).exercise.sets.map { it.weight })
    }

    @Test
    fun `a rest starts after a set and stops when the set is undone`() {
        val ticked = new.tick(0, 5_000)
        assertEquals(SetTimer(95_000, 90), ticked.timer)
        assertNull(ticked.tick(0, 6_000).timer)
        assertFalse(ticked.tick(0, 6_000).exercise.sets[0].done)
    }

    @Test
    fun `no rest after the last set of the workout`() {
        val all = new.tick(0, 1).tick(1, 1).tick(2, 1).tick(0, 1, 2).tick(0, 1, 1)
        assertEquals(1, all.setsLeft)
        assertNull(all.tick(1, 1, 1).timer)
    }

    @Test
    fun `a timed set is done when its time is over and then the rest starts`() {
        val running = new.goTo(1).startSetTimer(0)
        assertEquals(SetTimer(30_000, 30, 1), running.timer)
        val after = running.timerEnded(running.timer!!, 30_000)
        assertTrue(after.exercise.sets[0].done)
        assertEquals(SetTimer(90_000, 60), after.timer)
        assertEquals(SetTimer(1_200_000, 1200, 2), new.goTo(2).startSetTimer(0).timer)
    }

    @Test
    fun `an old timer changes nothing and one side is not the whole set`() {
        val running = new.goTo(1).startSetTimer(0)
        assertEquals(running, running.timerEnded(SetTimer(1, 1), 0))
        val sides = Workout("", listOf(PlannedExercise("plank", 2, Goal(30, unit = Goal.Unit.Seconds, eachSide = true), 60))).begin(History(), day, 0).startSetTimer(0)
        assertEquals(sides.stopTimer(), sides.timerEnded(sides.timer!!, 30_000))
    }

    @Test
    fun `a timer can be longer or shorter`() {
        val resting = new.tick(0, 0)
        assertEquals(SetTimer(105_000, 105), resting.changeTimer(15, 1_000).timer)
        assertNull(resting.changeTimer(-15, 80_000).timer)
    }

    @Test
    fun `swap keeps the number of sets and brings the last weight of the new exercise`() {
        val history = History().add(finished(1, DoneSet(20.0, 9)))
        val press = exercise("bench", "Bench", "Chest", Level.Beginner)
        val start = Workout("", listOf(PlannedExercise("fly", 2, Goal(10), 60))).begin(history, day, 0).tick(0, 0)
        assertEquals(SessionExercise("bench", Goal(10), 60, List(2) { WorkSet(20.0, 9) }), start.swap(press, history).exercise)
    }

    @Test
    fun `only done sets are kept`() {
        assertNull(new.finish())
        val done = new.setWeight(0, 40.0).tick(0, 61_000).goTo(2).tick(0, 121_000).finish()!!
        assertEquals(listOf("bench", "walk"), done.exercises.map { it.exercise })
        assertEquals(listOf(DoneSet(40.0, 8)), done.exercises[0].sets)
        assertEquals(120, done.seconds)
        assertEquals(1, done.sets)
        assertEquals(20, done.cardioMinutes)
        assertEquals(320.0, done.lifted, 0.0)
    }

    @Test
    fun `a best weight needs an earlier one to beat`() {
        val first = finished(1, DoneSet(40.0, 8))
        val second = finished(2, DoneSet(42.5, 8))
        val history = History().add(second).add(first).add(second)
        assertEquals(listOf(first, second), history.workouts)
        assertTrue(history.newBests(first).isEmpty())
        assertEquals(listOf("bench"), history.newBests(second).map { it.exercise })
        assertTrue(history.newBests(finished(3, DoneSet(42.5, 12))).isEmpty())
    }

    @Test
    fun `kg is asked only where there is a weight`() {
        assertTrue(exercise("a", "Curl", "Biceps", null, "Dumbbell").hasWeight)
        assertFalse(exercise("a", "Push Up", "Chest", null, "Bodyweight").hasWeight)
        assertFalse(exercise("a", "Walk", "Quads", null, "Machine", "Cardio").hasWeight)
        assertTrue(exercise("a", "Curl", "Biceps", null).copy(equipment = emptyList()).hasWeight)
    }

    @Test
    fun `a workout without a set for an hour is not busy`() {
        val session = Session("", 0, 1_000, emptyList())
        val hour = 60 * 60 * 1000L
        assertEquals(true, session.isBusy(hour))
        assertEquals(false, session.isBusy(1_000 + hour))
        assertEquals(true, session.copy(lastSetAt = hour).isBusy(1_000 + hour))
    }
}
