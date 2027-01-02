package app.fitness.core.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.LocalDate

class PlanTest {
    private val week = Week.of(LocalDate.of(2027, 1, 4))
    private val bench = exercise("bench", "Bench Press", "Chest", Level.Intermediate, movement = "Push")
    private val fly = exercise("fly", "Fly", "Chest", Level.Beginner, movement = "Isolation")
    private val pushUp = exercise("push-up", "Push Up", "Chest", Level.Beginner, movement = "Push")
    private val dip = exercise("dip", "Dip", "Chest", Level.Advanced, movement = "Push")
    private val row = exercise("row", "Row", "Lats", Level.Beginner)
    private val bike = exercise("bike", "Bike", "Quads", Level.Beginner, movement = "Cardio")
    private val plank = exercise("plank", "Side Plank", "Core", Level.Beginner)
    private val all = listOf(row, fly, pushUp, dip, bike, bench)
    private val chest = Workout("Chest").toggle(bench)

    @Test
    fun `new exercises get sets, seconds or minutes`() {
        assertEquals(listOf(Goal.Unit.Reps, Goal.Unit.Minutes, Goal.Unit.Seconds), listOf(bench, bike, plank).map { it.planned().goal.unit })
    }

    @Test
    fun `sets, cardio and time leave each other alone`() {
        val day = chest.toggle(bike)
        assertEquals(listOf(3, 20, 30), listOf(day.sets, day.cardioMinutes, day.minutes))
        assertTrue(day.toggle(bike).toggle(bench).isRest)
    }

    @Test
    fun `finds the next training day and each workout once`() {
        val monday = LocalDate.of(2027, 1, 4)
        val plan = Plan().edit(week, mapOf(MONDAY to chest, FRIDAY to chest), EditScope.AllFutureWeeks)
        assertEquals(monday.plusDays(4) to chest, plan.nextAfter(monday))
        assertEquals(monday.plusDays(7) to chest, plan.nextAfter(monday.plusDays(4)))
        assertNull(Plan().nextAfter(monday))
        assertEquals(listOf(chest), plan.workouts(week))
    }

    @Test
    fun `a goal keeps its range and never goes below one`() {
        assertEquals(Goal(9, 13), Goal(8, 12).step(up = true))
        assertNull(Goal(1).step(up = false))
        assertNull(Goal(5, unit = Goal.Unit.Minutes).step(up = false))
    }

    @Test
    fun `a swap keeps the sets unless it is counted another way`() {
        val item = PlannedExercise("bench", 4, Goal(5, 8), 120)
        assertEquals(item.copy(exercise = "fly"), item.swapFor(fly))
        assertEquals(bike.planned(), item.swapFor(bike))
    }

    @Test
    fun `swaps stay in the muscle group, the closest first`() {
        assertEquals(listOf(pushUp, dip, fly), all.alternativesTo(bench, Difficulty.Similar))
        assertEquals(listOf(pushUp, fly), all.alternativesTo(bench, Difficulty.Easier))
        assertEquals(listOf(dip), all.alternativesTo(bench, Difficulty.Harder))
        assertEquals(listOf(Difficulty.Similar, Difficulty.Harder), fly.difficulties())
    }

    @Test
    fun `muscles of the day come first`() {
        assertEquals(row, all.suggestedFor(Workout("Pull day")).first())
        assertEquals(setOf(fly, pushUp, dip, bench), all.suggestedFor(chest).take(4).toSet())
        val curl = exercise("curl", "Curl", "Biceps", Level.Beginner)
        val carry = exercise("carry", "Carry", "Forearms", Level.Beginner)
        assertEquals("the same muscle before the same group", listOf(curl, carry), (listOf(carry, curl) + all).suggestedFor(Workout().toggle(curl)).take(2))
    }

    @Test
    fun `moving swaps two days and copying keeps both`() {
        val plan = Plan().edit(week, mapOf(MONDAY to chest, FRIDAY to Workout("Back").toggle(row)), EditScope.AllFutureWeeks)
        val moved = plan.edit(week, plan.week(week).moving(chest, MONDAY, FRIDAY), EditScope.OnlyThisWeek)
        assertEquals(listOf("Back", "Chest"), listOf(MONDAY, FRIDAY).map { moved.workout(week, it).name })
        val copied = plan.edit(week, copying(chest, MONDAY, FRIDAY), EditScope.OnlyThisWeek)
        assertEquals(listOf("Chest", "Chest"), listOf(MONDAY, FRIDAY).map { copied.workout(week, it).name })
    }

    @Test
    fun `own templates are saved, used, deleted and stored`() {
        val plan = Plan().edit(week, mapOf(MONDAY to chest), EditScope.OnlyThisWeek).saveTemplate("A", week).saveTemplate("B", week)
        assertEquals(listOf("A", "B"), plan.templates.map { it.name })
        assertEquals(2, plan.templates.map { it.id }.toSet().size)
        assertEquals(chest, plan.use(plan.templates[0], week.date(MONDAY)).workout(week + 9, MONDAY))
        assertEquals(listOf("B"), plan.deleteTemplate(plan.templates[0].id).templates.map { it.name })
        assertEquals(plan, Json.decodeFromString<Plan>(Json.encodeToString(plan)))
    }
}
