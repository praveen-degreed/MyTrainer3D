package app.fitness.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate

class WeekScheduleTest {
    private val week = Week.of(LocalDate.of(2027, 1, 1))
    private val plan = WeekSchedule<String>().edit(week, mapOf(MONDAY to "legs"), EditScope.AllFutureWeeks)

    @Test
    fun `a week starts on Monday, also across a new year`() {
        assertEquals(LocalDate.of(2026, 12, 28), week.date(MONDAY))
        assertEquals(week, Week.of(LocalDate.of(2027, 1, 3)))
        assertEquals(week + 1, Week.of(LocalDate.of(2027, 1, 4)))
        for (day in DayOfWeek.entries) assertEquals(day, week.date(day).dayOfWeek)
    }

    @Test
    fun `a plan repeats from its first week and not before`() {
        assertEquals("legs", plan[week + 50, MONDAY])
        assertNull(plan[week + -1, MONDAY])
        assertNull(plan[week, TUESDAY])
    }

    @Test
    fun `only this week changes one week`() {
        val edited = plan.edit(week + 1, mapOf(MONDAY to "back"), EditScope.OnlyThisWeek)
        assertEquals(listOf("legs", "back", "legs"), (0..2).map { edited[week + it, MONDAY] })
        assertTrue(edited.isChanged(week + 1, MONDAY))
        assertFalse(edited.isChanged(week, MONDAY))
    }

    @Test
    fun `all future weeks replaces later changes and keeps earlier weeks`() {
        val edited = plan.edit(week, mapOf(MONDAY to "once"), EditScope.OnlyThisWeek)
            .edit(week + 3, mapOf(MONDAY to "later"), EditScope.OnlyThisWeek)
            .edit(week + 2, mapOf(MONDAY to "new"), EditScope.AllFutureWeeks)
        assertEquals(listOf("once", "legs", "new", "new"), (0..3).map { edited[week + it, MONDAY] })
    }

    @Test
    fun `a new plan in the middle of a week leaves the days before it alone`() {
        val edited = plan.replaceFrom(week.date(THURSDAY), mapOf(MONDAY to "push", THURSDAY to "pull"))
        assertEquals("legs", edited[week, MONDAY])
        assertEquals("push", edited[week + 1, MONDAY])
        assertEquals("pull", edited[week, THURSDAY])
    }
}
