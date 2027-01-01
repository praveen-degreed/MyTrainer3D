package app.fitness.core.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.fitness.core.model.Body
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("preferences")

/** Small choices of the user. */
class Preferences(context: Context) {
    private val store = context.applicationContext.store

    val savedExercises: Flow<Set<String>> = store.data.map { it[SAVED].orEmpty() }
    val body: Flow<Body> = store.data.map { values -> Body.entries.find { it.name == values[BODY] } ?: Body.Male }

    suspend fun toggleSaved(id: String) {
        store.edit {
            val saved = it[SAVED].orEmpty()
            it[SAVED] = if (id in saved) saved - id else saved + id
        }
    }

    suspend fun setBody(body: Body) {
        store.edit { it[BODY] = body.name }
    }

    private companion object {
        val SAVED = stringSetPreferencesKey("savedExercises")
        val BODY = stringPreferencesKey("body")
    }
}
