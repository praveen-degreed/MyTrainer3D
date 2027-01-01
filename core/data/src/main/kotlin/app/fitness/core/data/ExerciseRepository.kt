package app.fitness.core.data

import android.content.Context
import app.fitness.core.model.Exercise
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.serialization.json.Json

/** The exercises inside the app. They are read once. */
class ExerciseRepository(context: Context, scope: CoroutineScope) {
    private val loaded: Deferred<List<Exercise>> = scope.async(Dispatchers.IO) {
        parseExercises(context.assets.open("exercises.json").use { it.readBytes() }.decodeToString())
    }

    suspend fun exercises(): List<Exercise> = loaded.await()

    suspend fun exercise(id: String): Exercise? = exercises().find { it.id == id }
}

internal fun parseExercises(json: String): List<Exercise> = Json.decodeFromString(json)
