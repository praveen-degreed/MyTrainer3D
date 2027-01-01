package app.fitness.core.data

import app.fitness.core.model.DayLog
import app.fitness.core.model.Diary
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

    @Test
    fun `a backup replaces the diary, also before its file was read`() = runBlocking {
        val file = files.root.resolve("diary.json").apply { writeText("""{"days":{"1":{"minutes":5}}}""") }
        val diary = DiaryRepository(file, scope)
        val new = Diary().change(day) { it.copy(minutes = 30) }
        diary.replace(new)
        assertEquals(new, diary.diary.first())
        withTimeout(5_000) { while ("30" !in file.readText()) delay(10) }
        scope.cancel()
    }
}
