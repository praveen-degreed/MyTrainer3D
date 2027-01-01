package app.fitness.core.data

import app.fitness.core.model.DayLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

class DiaryRepositoryTest {
    @get:Rule
    val files = TemporaryFolder()
    private val scope = CoroutineScope(Dispatchers.Default)
    private val day = LocalDate.of(2027, 1, 1)

    @Test
    fun `a day is saved and an older file without the newer fields still opens`() = runBlocking {
        val file = files.root.resolve("diary.json").apply { writeText("""{"days":{"${day.toEpochDay()}":{"weight":74.5}}}""") }
        val diary = DiaryRepository(file, scope)
        assertEquals(DayLog(weight = 74.5), diary.diary.first()[day])
        diary.change(day) { it.copy(note = "Good") }
        assertEquals(DayLog(weight = 74.5, note = "Good"), diary.diary.first()[day])
        withTimeout(5_000) { while ("Good" !in file.readText()) delay(10) }
        scope.cancel()
    }
}
