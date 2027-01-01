package app.fitness.core.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/**
 * One value in one file. DataStore writes a new file before it replaces the old one, so a crash cannot leave half of it.
 * A file that cannot be read must not stop the app at every start: it is kept aside and [empty] takes its place.
 * Create it only once for each file.
 */
internal fun <T> jsonStore(file: File, type: KSerializer<T>, empty: T): DataStore<T> = DataStoreFactory.create(
    object : Serializer<T> {
        override val defaultValue = empty

        override suspend fun readFrom(input: InputStream): T = try {
            json.decodeFromString(type, input.readBytes().decodeToString())
        } catch (e: SerializationException) {
            throw CorruptionException("${file.name} cannot be read", e)
        }

        override suspend fun writeTo(t: T, output: OutputStream) = output.write(json.encodeToString(type, t).encodeToByteArray())
    },
    ReplaceFileCorruptionHandler {
        file.copyTo(file.resolveSibling("${file.name}.broken"), overwrite = true)
        empty
    },
) { file }
