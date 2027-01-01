package app.fitness.core.download

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.Serializable
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipFile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class Pack(val file: String, val bytes: Long, val unpackedBytes: Long, val sha256: String)

@Serializable
internal data class PackList(val packs: List<Pack>)

internal class NoSpaceException : IOException("Not enough free space")

/**
 * Puts the packs into [folder]. A finished pack leaves a marker, and a partly downloaded one stays in [temporary],
 * so a stopped download carries on from where it was.
 */
internal class PackInstaller(
    private val packs: List<Pack>, private val baseUrl: String, private val folder: File, private val temporary: File,
    private val retryDelay: Duration = 2.seconds,
) {
    val totalBytes = packs.sumOf { it.bytes }
    private val missing get() = packs.filterNot { marker(it).exists() }
    val isComplete get() = missing.isEmpty()
    val doneBytes get() = packs.sumOf { if (marker(it).exists()) it.bytes else partial(it).length() }

    /** Blocks, so call it on an IO thread. */
    suspend fun install(onProgress: (Long) -> Unit) {
        folder.mkdirs()
        temporary.mkdirs()
        val left = missing
        val needed = left.sumOf { it.unpackedBytes } + (left.maxOfOrNull { it.bytes } ?: 0)
        if (folder.usableSpace in 0 until needed) throw NoSpaceException()
        for (pack in left) {
            val part = partial(pack)
            if (part.length() != pack.bytes) downloadWithRetries(pack, part, onProgress)
            if (part.sha256() != pack.sha256) {
                part.delete()
                throw IOException("${pack.file} arrived damaged")
            }
            unpack(part)
            marker(pack).createNewFile()
            part.delete()
            onProgress(doneBytes)
        }
    }

    /** Mobile connections drop often. Each try carries on from the last byte, and only tries that bring nothing new are counted. */
    private suspend fun downloadWithRetries(pack: Pack, part: File, onProgress: (Long) -> Unit) {
        var failures = 0
        while (part.length() != pack.bytes) {
            val before = part.length()
            try {
                download(pack, part, onProgress)
                if (part.length() < pack.bytes) throw IOException("${pack.file} ended early")
            } catch (error: IOException) {
                failures = if (part.length() > before) 1 else failures + 1
                if (failures > RETRIES) throw error
                delay(retryDelay * failures)
            }
        }
    }

    private suspend fun download(pack: Pack, part: File, onProgress: (Long) -> Unit) {
        if (part.length() > pack.bytes) part.delete()
        val connection = URL(baseUrl + pack.file).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT
            connection.readTimeout = TIMEOUT
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (part.length() > 0) connection.setRequestProperty("Range", "bytes=${part.length()}-")
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) throw IOException("${pack.file}: HTTP $code")
            val before = doneBytes - part.length()
            connection.inputStream.use { input ->
                // A server that ignores the range sends the file from its start.
                java.io.FileOutputStream(part, code == HttpURLConnection.HTTP_PARTIAL).use { output ->
                    var size = if (code == HttpURLConnection.HTTP_PARTIAL) part.length() else 0
                    val buffer = ByteArray(1 shl 16)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        size += read
                        if (size > pack.bytes) throw IOException("${pack.file} is too long")
                        output.write(buffer, 0, read)
                        onProgress(before + size)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun unpack(zip: File) = ZipFile(zip).use { archive ->
        for (entry in archive.entries()) {
            val file = folder.resolve(entry.name)
            if (!file.canonicalPath.startsWith(folder.canonicalPath + File.separator)) throw IOException("Bad path: ${entry.name}")
            file.parentFile!!.mkdirs()
            archive.getInputStream(entry).use { input -> file.outputStream().use(input::copyTo) }
        }
    }

    private fun marker(pack: Pack) = folder.resolve("${pack.file}.done")
    private fun partial(pack: Pack) = temporary.resolve("${pack.file}.part")

    private fun File.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        inputStream().use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val TIMEOUT = 20_000
        const val RETRIES = 4
    }
}
