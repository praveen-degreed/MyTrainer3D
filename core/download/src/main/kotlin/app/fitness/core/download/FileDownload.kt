package app.fitness.core.download

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class NoSpaceException : IOException("Not enough free space")

internal fun openConnection(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
    connectTimeout = 20_000
    readTimeout = 20_000
}

/** One file with a known size and SHA-256. What arrived is kept in [part], so a stopped download carries on from there. */
internal class FileDownload(
    private val url: String, private val bytes: Long, private val sha256: String, private val part: File, private val retryDelay: Duration = 2.seconds,
) {
    /**
     * Returns when [part] is complete and correct. A damaged file is deleted. Blocks, so call it on an IO thread.
     * Mobile connections drop often: each try carries on from the last byte, and only tries that bring nothing new are counted.
     */
    suspend fun run(onProgress: (Long) -> Unit) {
        var failures = 0
        while (part.length() != bytes) {
            val before = part.length()
            try {
                download(onProgress)
                if (part.length() < bytes) throw IOException("$url ended early")
            } catch (error: IOException) {
                failures = if (part.length() > before) 1 else failures + 1
                if (failures > RETRIES) throw error
                delay(retryDelay * failures)
            }
        }
        if (part.sha256() != sha256) {
            part.delete()
            throw IOException("$url arrived damaged")
        }
    }

    private suspend fun download(onProgress: (Long) -> Unit) {
        if (part.length() > bytes) part.delete()
        val connection = openConnection(url)
        try {
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (part.length() > 0) connection.setRequestProperty("Range", "bytes=${part.length()}-")
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) throw IOException("$url: HTTP $code")
            // A server that ignores the range sends the file from its start.
            val continues = code == HttpURLConnection.HTTP_PARTIAL
            connection.inputStream.use { input ->
                FileOutputStream(part, continues).use { output ->
                    var size = if (continues) part.length() else 0
                    val buffer = ByteArray(1 shl 16)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        size += read
                        if (size > bytes) throw IOException("$url is too long")
                        output.write(buffer, 0, read)
                        onProgress(size)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
    }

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
        const val RETRIES = 4
    }
}
