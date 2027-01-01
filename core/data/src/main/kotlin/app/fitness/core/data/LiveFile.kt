package app.fitness.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import java.io.File

/** A [jsonStore] for values that change while the user types. A change shows at once and never waits for the disk. The file follows. */
internal class LiveFile<T : Any>(file: File, type: KSerializer<T>, empty: T, scope: CoroutineScope) {
    private val store = jsonStore(file, type, empty)

    /** Null until the file is read. */
    private val current = MutableStateFlow<T?>(null)
    val value: Flow<T> = current.filterNotNull()

    init {
        scope.launch {
            current.value = store.data.first()
            value.collect { now -> store.updateData { now } }
        }
    }

    /** Nothing is on screen to change before the file is read, so an earlier change is left out. */
    fun update(change: (T) -> T) = current.update { it?.let(change) }

    /** Waits until the file is read, because reading would undo it. */
    suspend fun replace(new: T) {
        value.first()
        current.value = new
    }
}
