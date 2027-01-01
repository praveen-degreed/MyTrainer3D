package app.fitness.core.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences.Key
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.fitness.core.model.Body
import app.fitness.core.model.Tracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("preferences")

/** Small choices of the user. */
class Preferences(context: Context) {
    private val store = context.applicationContext.store

    val savedExercises: Flow<Set<String>> = store.data.map { it[SAVED].orEmpty() }
    val body: Flow<Body> = store.data.map { values -> Body.entries.find { it.name == values[BODY] } ?: Body.Male }

    /** The extra trackers that the user wants to see. */
    val trackers: Flow<Set<Tracker>> = store.data.map { values -> Tracker.entries.filterTo(mutableSetOf()) { it.name in values[TRACKERS].orEmpty() } }

    suspend fun toggleSaved(id: String) = toggle(SAVED, id)
    suspend fun toggle(tracker: Tracker) = toggle(TRACKERS, tracker.name)

    suspend fun setBody(body: Body) {
        store.edit { it[BODY] = body.name }
    }

    suspend fun replace(saved: Set<String>, body: Body, trackers: Set<Tracker>) {
        store.edit {
            it[SAVED] = saved
            it[BODY] = body.name
            it[TRACKERS] = trackers.map(Tracker::name).toSet()
        }
    }

    private suspend fun toggle(key: Key<Set<String>>, value: String) {
        store.edit {
            val old = it[key].orEmpty()
            it[key] = if (value in old) old - value else old + value
        }
    }

    private companion object {
        val TRACKERS = stringSetPreferencesKey("trackers")
        val SAVED = stringSetPreferencesKey("savedExercises")
        val BODY = stringPreferencesKey("body")
    }
}
