package app.fitness.core.data

import android.content.Context
import androidx.datastore.dataStoreFile
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.History
import app.fitness.core.model.Session
import app.fitness.core.model.Workout
import app.fitness.core.model.begin
import app.fitness.core.model.past
import app.fitness.core.model.planned
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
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
    suspend fun start(workout: Workout) = start(workout, free = false)

    /** Adds [exercise] to the free workout that is going on, or starts one with it. */
    suspend fun pick(exercise: Exercise) {
        val history = history.first()
        if (session.first() == null) start(Workout(exercises = listOf(exercise.planned())), free = true)
        else change { it.add(exercise, history) }
    }

    private suspend fun start(workout: Workout, free: Boolean) {
        running.value.first()
        val session = workout.begin(history.first(), LocalDate.now(), System.currentTimeMillis(), free)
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

    /** Writes down a workout of an earlier day, at noon or a little later. Returns its key. */
    suspend fun addPast(workout: Workout, date: LocalDate): Long {
        val noon = date.atTime(LocalTime.NOON).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        var start = 0L
        finished.updateData { history ->
            start = generateSequence(minOf(noon, System.currentTimeMillis())) { it + 1 }.first { history[it] == null }
            history.add(workout.past(history, date, start))
        }
        return start
    }

    suspend fun changeFinished(startedAt: Long, change: (FinishedWorkout) -> FinishedWorkout) {
        finished.updateData { history -> history[startedAt]?.let { history.add(change(it)) } ?: history }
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
