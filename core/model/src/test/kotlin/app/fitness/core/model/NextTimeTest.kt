package app.fitness.core.model

import app.fitness.core.model.Advice.Reason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextTimeTest {
    private val press = PlannedExercise("press", 2, Goal(8, 12), 90)
    private fun done(vararg sets: DoneSet, unit: Goal.Unit = Goal.Unit.Reps, skipped: Int = 0) = DoneExercise("press", unit, sets.toList(), skipped = skipped)
    private fun check(reason: Reason, by: Double, sets: List<WorkSet>, next: NextTime) = assertEquals(NextTime(sets, Advice(reason, by)), next)

    @Test
    fun `the first time has no weight`() {
        check(Reason.FirstTime, 0.0, List(2) { WorkSet(null, 8) }, press.next(null))
        check(Reason.FirstTime, 0.0, List(2) { WorkSet(null, 8) }, press.next(done(DoneSet(null, 30), unit = Goal.Unit.Seconds)))
    }

    @Test
    fun `reps go up first and then the weight`() {
        check(Reason.MoreReps, 1.0, listOf(WorkSet(20.0, 12), WorkSet(20.0, 9)), press.next(done(DoneSet(20.0, 12), DoneSet(20.0, 8))))
        check(Reason.MoreWeight, 2.5, List(2) { WorkSet(22.5, 8) }, press.next(done(DoneSet(20.0, 12), DoneSet(20.0, 13))))
        check(Reason.MoreWeight, 1.0, List(2) { WorkSet(6.0, 8) }, press.next(done(DoneSet(5.0, 12), DoneSet(5.0, 12))))
    }

    @Test
    fun `missed reps are tried again`() {
        check(Reason.Missed, 3.0, listOf(WorkSet(20.0, 8), WorkSet(20.0, 8)), press.next(done(DoneSet(20.0, 7), DoneSet(20.0, 6))))
        check(Reason.Same, 0.0, List(2) { WorkSet(20.0, 12) }, press.next(done(DoneSet(20.0, 12), skipped = 1)))
    }

    @Test
    fun `without weights it is one more rep`() =
        check(Reason.MoreReps, 1.0, listOf(WorkSet(null, 16), WorkSet(null, 6)), press.next(done(DoneSet(null, 15), DoneSet(null, 5))))

    @Test
    fun `a hold gets longer up to a minute and cardio stays`() {
        val plank = press.copy(goal = Goal(20, 40, Goal.Unit.Seconds))
        check(Reason.MoreTime, 5.0, listOf(WorkSet(null, 45), WorkSet(null, 60)), plank.next(done(DoneSet(null, 40), DoneSet(null, 58), unit = Goal.Unit.Seconds)))
        check(Reason.Same, 0.0, List(2) { WorkSet(null, 60) }, plank.next(done(DoneSet(null, 60), unit = Goal.Unit.Seconds)))
        val walk = PlannedExercise("walk", 1, Goal(20, unit = Goal.Unit.Minutes), 0)
        check(Reason.Same, 0.0, listOf(WorkSet(null, 25)), walk.next(done(DoneSet(null, 25), unit = Goal.Unit.Minutes)))
    }

    @Test
    fun `old workouts without a goal give no advice`() {
        assertNull(done(DoneSet(20.0, 12)).next())
        assertEquals(22.5, done(DoneSet(20.0, 12)).copy(goal = Goal(8, 12)).next()!!.sets[0].weight!!, 0.0)
    }
}
