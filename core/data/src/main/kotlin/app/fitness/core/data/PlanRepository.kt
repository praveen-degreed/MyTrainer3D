package app.fitness.core.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import app.fitness.core.model.Plan
import app.fitness.core.model.WorkoutTemplate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream

private const val FILE = "plan.json"

private var store: DataStore<Plan>? = null

/** One for the whole app: DataStore allows a file to be open only once. */
private fun planStore(context: Context): DataStore<Plan> = synchronized(PlanSerializer) {
    store ?: openPlan(context.dataStoreFile(FILE)).also { store = it }
}

/** A file that cannot be read must not stop the app at every start. It is kept aside and the plan starts empty. */
internal fun openPlan(file: File): DataStore<Plan> = DataStoreFactory.create(
    PlanSerializer,
    ReplaceFileCorruptionHandler {
        file.copyTo(file.resolveSibling("${file.name}.broken"), overwrite = true)
        Plan()
    },
) { file }

/** The user's weeks and own templates, and the ready-made templates inside the app. */
class PlanRepository(context: Context, scope: CoroutineScope) {
    private val store = planStore(context)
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
