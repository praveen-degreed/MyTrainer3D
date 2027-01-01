package app.fitness.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class DayPartTest {
    @Test
    fun `the greeting follows the clock`() {
        val parts = listOf("03:59", "04:00", "11:59", "12:00", "16:59", "17:00", "23:30").map { DayPart.of(LocalTime.parse(it)) }
        assertEquals(
            listOf(DayPart.Evening, DayPart.Morning, DayPart.Morning, DayPart.Afternoon, DayPart.Afternoon, DayPart.Evening, DayPart.Evening), parts,
        )
    }
}
