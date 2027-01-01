package app.fitness.core.data

import app.fitness.core.model.Backup
import app.fitness.core.model.Body
import app.fitness.core.model.DayLog
import app.fitness.core.model.Diary
import app.fitness.core.model.DoneExercise
import app.fitness.core.model.DoneSet
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.Goal
import app.fitness.core.model.History
import app.fitness.core.model.MealPlan
import app.fitness.core.model.Plan
import app.fitness.core.model.Tracker
import app.fitness.core.model.Week
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.time.LocalDate

class BackupTest {
    private val day = LocalDate.of(2027, 1, 1)
    private val assets = File("src/main/assets")
    private val backup = Backup(
        Backup.APP, Backup.VERSION, day.toEpochDay(),
        Plan().use(parseTemplates(assets.resolve("templates.json").readText()).first(), day).saveTemplate("Mine", Week.of(day)),
        MealPlan().use(parseFood(assets.resolve("food.json").readText()).charts.first(), day),
        Diary().change(day) { DayLog(weight = 74.5, note = "Good “day”") },
        History(listOf(FinishedWorkout("Chest", day.toEpochDay(), 1, 60, listOf(DoneExercise("bench", Goal.Unit.Reps, listOf(DoneSet(42.5, 8))))))),
        setOf("bench"), Body.Female, setOf(Tracker.Water), "Asha",
    )

    @Test
    fun `everything comes back`() = assertEquals(BackupFile.Ready(backup), readBackup(encodeBackup(backup).byteInputStream()))

    @Test
    fun `a backup without newer parts, or with unknown ones, opens`() {
        val text = """{"app":"MyTrainer3D","version":1,"day":20819,"body":"Female","later":{"a":1}}"""
        assertEquals(BackupFile.Ready(Backup(Backup.APP, 1, 20819, body = Body.Female)), decodeBackup(text))
    }

    @Test
    fun `other and broken files are refused`() {
        val good = encodeBackup(backup)
        val files = listOf(
            "", "hello", "{}", "[1]", """{"days":{}}""", """{"app":"Other","version":1,"day":1}""", good.dropLast(20),
            good.replace("\"Female\"", "\"Robot\""), """{"app":"MyTrainer3D","version":1,"day":1,"plan":7}""",
        )
        for (text in files) assertEquals(text.take(40), BackupFile.NotABackup, decodeBackup(text))
    }

    @Test
    fun `a file that is too big is refused`() = assertEquals(BackupFile.NotABackup, readBackup(ByteArray(21 * 1024 * 1024).inputStream()))

    @Test
    fun `a backup of a newer app is refused, even when it looks different`() =
        assertEquals(BackupFile.TooNew, decodeBackup("""{"app":"MyTrainer3D","version":2,"plan":7}"""))
}
