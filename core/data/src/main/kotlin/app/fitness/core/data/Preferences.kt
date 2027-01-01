package app.fitness.core.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences.Key
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.fitness.core.model.Body
import app.fitness.core.model.Profile
import app.fitness.core.model.Tracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("preferences")

/** Small choices of the user. */
class Preferences(context: Context) {
    private val store = context.applicationContext.store

    val savedExercises: Flow<Set<String>> = store.data.map { it[SAVED].orEmpty() }
    val profile: Flow<Profile> = store.data.map { values -> Profile(values[NAME].orEmpty(), Body.entries.find { it.name == values[BODY] } ?: Body.Male) }
    val body: Flow<Body> = profile.map { it.body }

    /** False until the user has answered, or skipped, the questions of the first start. */
    val introduced: Flow<Boolean> = store.data.map { NAME in it }

    /** If the app asks for the finger or the PIN of the phone. Null when the user has not chosen yet. It belongs to this phone, so it is not in the backup. */
    val lock: Flow<Boolean?> = store.data.map { it[LOCK] }

    /** The extra trackers that the user wants to see. */
    val trackers: Flow<Set<Tracker>> = store.data.map { values -> Tracker.entries.filterTo(mutableSetOf()) { it.name in values[TRACKERS].orEmpty() } }

    suspend fun toggleSaved(id: String) = toggle(SAVED, id)
    suspend fun toggle(tracker: Tracker) = toggle(TRACKERS, tracker.name)

    suspend fun setBody(body: Body) {
        store.edit { it[BODY] = body.name }
    }

    suspend fun setProfile(profile: Profile) {
        store.edit {
            it[NAME] = profile.name.trim().take(Profile.MAX_NAME)
            it[BODY] = profile.body.name
        }
    }

    suspend fun setLock(on: Boolean) {
        store.edit { it[LOCK] = on }
    }

    suspend fun replace(saved: Set<String>, profile: Profile, trackers: Set<Tracker>) {
        store.edit {
            it[SAVED] = saved
            // An older backup has no name. It must not remove the one that is here.
            if (profile.name.isNotEmpty()) it[NAME] = profile.name
            it[BODY] = profile.body.name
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
        val LOCK = booleanPreferencesKey("lock")
        val SAVED = stringSetPreferencesKey("savedExercises")
        val NAME = stringPreferencesKey("name")
        val BODY = stringPreferencesKey("body")
    }
}
