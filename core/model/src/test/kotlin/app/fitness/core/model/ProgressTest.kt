package app.fitness.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ProgressTest {
    private val monday = LocalDate.of(2027, 1, 4)
    private val bench = exercise("bench", "Bench", "Chest", null).copy(muscles = listOf(Exercise.Muscle("Chest", 1f), Exercise.Muscle("Front Delts", 0.5f), Exercise.Muscle("Side Delts", 0.25f)))
    private val walk = exercise("walk", "Walk", "Quads", null, movement = "Cardio")

    private fun trained(date: LocalDate, vararg done: DoneExercise, at: Long = date.toEpochDay() * 10) = FinishedWorkout("", date.toEpochDay(), at, 60, done.toList())
    private fun lift(weight: Double?, sets: Int = 1, id: String = "bench") = DoneExercise(id, Goal.Unit.Reps, List(sets) { DoneSet(weight, 8) })
    private fun history(vararg workouts: FinishedWorkout) = workouts.fold(History()) { all, it -> all.add(it) }
    private fun week(start: LocalDate, days: Int) = Array(days) { trained(start.plusDays(it * 2L), lift(40.0)) }

    @Test
    fun `weeks in a row need three days each`() {
        val before = history(*week(monday.minusWeeks(1), 3), *week(monday.minusWeeks(2), 4), *week(monday.minusWeeks(3), 2), *week(monday.minusWeeks(4), 3))
        assertEquals("a new week does not break it", 2, before.goodWeeksInARow(monday))
        assertEquals("this week counts when it is good", 3, week(monday, 3).fold(before, History::add).goodWeeksInARow(monday.plusDays(4)))
        assertEquals("a whole week without it ends the row", 0, before.goodWeeksInARow(monday.plusWeeks(1)))
        assertEquals(0, History().goodWeeksInARow(monday))
    }

    @Test
    fun `two workouts on one day are one day`() {
        val twice = history(trained(monday, lift(1.0), at = 1), trained(monday, lift(1.0), at = 2), trained(monday.plusDays(1), lift(1.0), at = 3))
        assertEquals(0, twice.goodWeeksInARow(monday.plusDays(1)))
    }

    @Test
    fun `a helping group counts for its biggest share`() {
        val sets = history(trained(monday, lift(40.0, sets = 4), DoneExercise("walk", Goal.Unit.Minutes, listOf(DoneSet(null, 20)))), trained(monday.minusDays(1), lift(40.0)))
            .setsByGroup(Week.of(monday), listOf(bench, walk).associateBy { it.id })
        assertEquals(4.0, sets.getValue(MuscleGroup.Chest), 0.0)
        assertEquals(2.0, sets.getValue(MuscleGroup.Shoulders), 0.0)
        assertEquals(0.0, sets.getValue(MuscleGroup.Legs), 0.0)
        assertNull(sets[MuscleGroup.Cardio])
    }

    @Test
    fun `active minutes are cardio and what was written down`() {
        val history = history(trained(monday, DoneExercise("walk", Goal.Unit.Minutes, listOf(DoneSet(null, 20)))))
        val diary = Diary().change(monday) { it.copy(minutes = 15) }.change(monday.plusDays(6)) { it.copy(minutes = 30) }.change(monday.plusDays(7)) { it.copy(minutes = 99) }
        assertEquals(65, activeMinutes(Week.of(monday), history, diary))
    }

    @Test
    fun `best weight of each day and the most used lifts`() {
        val history = history(
            trained(monday, lift(40.0), at = 1), trained(monday, lift(45.0), at = 2), trained(monday.plusDays(2), lift(42.5), lift(10.0, id = "curl"), lift(null, id = "pushup"), at = 3),
        )
        assertEquals(listOf(Point(monday, 45.0), Point(monday.plusDays(2), 42.5)), history.bestWeights("bench"))
        assertEquals(listOf("bench", "curl"), history.liftsByUse())
    }

    @Test
    fun `the diary keeps weights in order and drops empty days`() {
        val diary = Diary().change(monday.plusDays(1)) { it.copy(weight = 74.0) }.change(monday) { it.copy(weight = 75.0) }
        assertEquals(listOf(75.0, 74.0), diary.weights.map { it.value })
        assertEquals(Point(monday, 75.0), diary.lastWeightBefore(monday.plusDays(1)))
        assertEquals(Diary().change(monday) { it.copy(weight = 75.0) }, diary.change(monday.plusDays(1)) { DayLog() })
    }

    @Test
    fun `tired muscles are those of today and yesterday with their strong helpers`() {
        val all = listOf(bench, walk).associateBy { it.id }
        val history = history(trained(monday, lift(40.0), DoneExercise("walk", Goal.Unit.Minutes, listOf(DoneSet(null, 20)))))
        assertEquals(setOf(MuscleGroup.Chest, MuscleGroup.Shoulders), history.tiredGroups(monday.plusDays(1), all))
        assertEquals(emptySet<MuscleGroup>(), history.tiredGroups(monday.plusDays(2), all))
        assertEquals(setOf(MuscleGroup.Chest), history.workouts[0].groups(all))
    }
}
