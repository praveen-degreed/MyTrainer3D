package app.fitness.core.data

import android.content.Context
import androidx.datastore.dataStoreFile
import app.fitness.core.model.Plan
import app.fitness.core.model.WorkoutTemplate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

/** The user's weeks and own templates, and the ready-made templates inside the app. Create it only once. */
class PlanRepository(context: Context, scope: CoroutineScope) {
    private val store = jsonStore(context.dataStoreFile("plan.json"), Plan.serializer(), Plan())
    private val readyMade = scope.async(Dispatchers.IO, CoroutineStart.LAZY) { parseTemplates(context.readAsset("templates.json")) }

    val plan: Flow<Plan> = store.data

    suspend fun readyMadeTemplates(): List<WorkoutTemplate> = readyMade.await()

    suspend fun update(change: (Plan) -> Plan) {
        store.updateData { change(it) }
    }
}

internal fun parseTemplates(json: String): List<WorkoutTemplate> = Json.decodeFromString(json)
