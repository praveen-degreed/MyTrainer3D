package app.fitness.core.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import app.fitness.core.model.Plan
import app.fitness.core.model.WorkoutTemplate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

private val Context.planStore by dataStore("plan.json", PlanSerializer)

/** The user's weeks and own templates, and the ready-made templates inside the app. */
class PlanRepository(context: Context, scope: CoroutineScope) {
    private val store = context.applicationContext.planStore
    private val readyMade = scope.async(Dispatchers.IO, CoroutineStart.LAZY) { parseTemplates(context.readAsset("templates.json")) }

    val plan: Flow<Plan> = store.data

    suspend fun readyMadeTemplates(): List<WorkoutTemplate> = readyMade.await()

    suspend fun update(change: (Plan) -> Plan) {
        store.updateData { change(it) }
    }
}

internal fun parseTemplates(json: String): List<WorkoutTemplate> = Json.decodeFromString(json)

/** DataStore writes a new file before it replaces the old one, so a crash cannot leave half a plan. */
internal object PlanSerializer : Serializer<Plan> {
    private val json = Json { ignoreUnknownKeys = true }
    override val defaultValue = Plan()

    override suspend fun readFrom(input: InputStream): Plan = try {
        json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("The plan file cannot be read", e)
    }

    override suspend fun writeTo(t: Plan, output: OutputStream) = output.write(json.encodeToString(t).encodeToByteArray())
}
