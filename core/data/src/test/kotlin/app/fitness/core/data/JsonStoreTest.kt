package app.fitness.core.data

import app.fitness.core.model.Plan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class JsonStoreTest {
    @get:Rule
    val files = TemporaryFolder()

    @Test
    fun `a damaged file is kept aside and the app starts empty`() = runBlocking {
        val file = files.root.resolve("plan.json").apply { writeText("{broken") }
        assertEquals(Plan(), jsonStore(file, Plan.serializer(), Plan()).data.first())
        assertEquals("{broken", files.root.resolve("plan.json.broken").readText())
    }
}
