package app.fitness.core.data

import android.content.Context
import androidx.datastore.dataStoreFile
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.History
import app.fitness.core.model.Session
import app.fitness.core.model.Workout
import app.fitness.core.model.begin
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

/** The workout that is going on and the finished ones. Create it only once. */
class WorkoutRepository internal constructor(sessionFile: File, historyFile: File, scope: CoroutineScope) {
    constructor(context: Context, scope: CoroutineScope) : this(context.dataStoreFile("session.json"), context.dataStoreFile("history.json"), scope)

    @Serializable
    internal data class Running(val session: Session? = null)

    private val running = LiveFile(sessionFile, Running.serializer(), Running(), scope)
    private val finished = jsonStore(historyFile, History.serializer(), History())

    /** Null when no workout is going on. */
    val session: Flow<Session?> = running.value.map { it.session }
    val history: Flow<History> = finished.data

    /** Does nothing when a workout is already going on. */
    suspend fun start(workout: Workout) {
        running.value.first()
        val session = workout.begin(history.first(), LocalDate.now(), System.currentTimeMillis())
        running.update { if (it.session == null) Running(session) else it }
    }

    fun change(change: (Session) -> Session) = running.update { now -> Running(now.session?.let(change)) }

    /** Saves the done sets and ends the workout. Null when nothing was done: then it goes on. */
    suspend fun finish(): FinishedWorkout? {
        val done = session.first()?.finish() ?: return null
        finished.updateData { it.add(done) }
        stop()
        return done
    }

    /** Ends the workout without saving it. */
    fun stop() = running.update { Running() }

    suspend fun replaceHistory(history: History) {
        finished.updateData { history }
    }

    suspend fun delete(startedAt: Long) {
        finished.updateData { it.remove(startedAt) }
    }
}
