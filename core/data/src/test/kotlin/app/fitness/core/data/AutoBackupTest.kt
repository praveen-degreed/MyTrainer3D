package app.fitness.core.data

import app.fitness.core.model.Backup
import app.fitness.core.model.Diary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

class AutoBackupTest {
    private class Drive : AutoBackup.FileAccess {
        val written = mutableListOf<Backup>()
        val released = mutableListOf<String>()

        @Volatile
        var works = true
        var keeps = true
        override fun keep(file: String) = keeps
        override fun release(file: String) {
            released += file
        }

        override suspend fun write(file: String, backup: Backup): Boolean {
            if (works) synchronized(written) { written += backup }
            return works
        }
    }

    @get:Rule
    val files = TemporaryFolder()
    private val scope = CoroutineScope(Dispatchers.Default)
    private val empty = Backup(Backup.APP, Backup.VERSION, 20819)
    private val content = MutableStateFlow(minutes(1))
    private val drive = Drive()

    private fun minutes(count: Int) = empty.copy(diary = Diary().change(LocalDate.of(2027, 1, 1)) { it.copy(minutes = count) })
    private fun start(scope: CoroutineScope = this.scope) = AutoBackup(files.root.resolve("auto_backup.json"), content, scope, drive, 50.milliseconds)
    private suspend fun until(check: suspend () -> Boolean) = withTimeout(5_000) { while (!check()) delay(10) }

    @After
    fun stop() = scope.cancel()

    @Test
    fun `it saves at once, after a change, and not without one`() = runBlocking {
        val auto = start()
        assertTrue(auto.turnOn("a"))
        assertEquals(listOf(minutes(1)), drive.written)
        content.value = minutes(2)
        until { drive.written.size == 2 }
        content.value = minutes(2).copy(day = 20820)
        delay(300)
        assertEquals(listOf(minutes(1), minutes(2)), drive.written)
    }

    @Test
    fun `what could not be saved is saved with the next change`() = runBlocking {
        val auto = start()
        auto.turnOn("a")
        drive.works = false
        content.value = minutes(2)
        until { auto.status.first().failed }
        drive.works = true
        content.value = minutes(3)
        until { !auto.status.first().failed }
        assertEquals(minutes(3), drive.written.last())
    }

    @Test
    fun `after a backup is loaded it is on at once, even without internet`() = runBlocking {
        val auto = start()
        auto.turnOn("old")
        drive.works = false
        auto.resume("a")
        assertEquals("a", auto.status.first().file)
        assertEquals(listOf("old"), drive.released)
        until { auto.status.first().failed }
        drive.works = true
        content.value = minutes(2)
        until { !auto.status.first().failed }
        assertEquals(minutes(2), drive.written.last())
    }

    @Test
    fun `an app without data does not replace a backup`() = runBlocking {
        start().turnOn("a")
        content.value = empty
        delay(300)
        assertEquals(listOf(minutes(1)), drive.written)
    }

    @Test
    fun `off saves nothing and gives the file back`() = runBlocking {
        val auto = start()
        auto.turnOn("a")
        auto.turnOff()
        content.value = minutes(2)
        delay(300)
        assertEquals(1, drive.written.size)
        assertEquals(listOf("a"), drive.released)
        assertNull(auto.status.first().file)
    }

    @Test
    fun `a place that does not work is not turned on and the old file stays`() = runBlocking {
        val auto = start()
        auto.turnOn("a")
        drive.keeps = false
        assertFalse(auto.turnOn("b"))
        drive.keeps = true
        drive.works = false
        assertFalse(auto.turnOn("c"))
        assertEquals("a", auto.status.first().file)
        assertEquals(listOf("c"), drive.released)
    }
}
