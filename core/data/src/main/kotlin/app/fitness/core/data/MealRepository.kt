package app.fitness.core.data

import android.content.Context
import androidx.datastore.dataStoreFile
import app.fitness.core.model.Food
import app.fitness.core.model.MealPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

/** The user's meals, and the dishes and charts inside the app. Create it only once. */
class MealRepository(context: Context, scope: CoroutineScope) {
    private val store = jsonStore(context.dataStoreFile("meals.json"), MealPlan.serializer(), MealPlan())
    private val food = scope.async(Dispatchers.IO, CoroutineStart.LAZY) { parseFood(context.readAsset("food.json")) }

    val plan: Flow<MealPlan> = store.data

    suspend fun food(): Food = food.await()

    suspend fun update(change: (MealPlan) -> MealPlan) {
        store.updateData { change(it) }
    }
}

internal fun parseFood(json: String): Food = Json.decodeFromString(json)
