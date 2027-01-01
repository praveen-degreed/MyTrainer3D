package app.fitness.core.google

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

private const val FILE = "MyTrainer3D-backup.json"
private const val JSON = "application/json; charset=UTF-8"
private val json = Json { ignoreUnknownKeys = true }

@Serializable
private data class Person(@SerialName("given_name") val first: String = "", val name: String = "")

@Serializable
private data class Found(val files: List<Item> = emptyList()) {
    @Serializable
    data class Item(val id: String)
}

/** The few calls to Google's servers. All throw an [IOException] when they fail. Google takes files up to 5 MB this way, which is many years of training. */
internal class GoogleWeb(private val token: suspend () -> String, private val base: String = "https://www.googleapis.com", private val forget: suspend (String) -> Unit) {
    suspend fun name(): String = decode<Person>(call("/oauth2/v3/userinfo")).run { first.ifBlank { name } }

    suspend fun read(): String? = file()?.let { call("/drive/v3/files/$it?alt=media") }

    suspend fun write(text: String) {
        val old = file()
        if (old != null) {
            call("/upload/drive/v3/files/$old?uploadType=media", Body("PATCH", JSON, text))
            return
        }
        val line = UUID.randomUUID().toString()
        val about = """{"name":"$FILE","parents":["appDataFolder"]}"""
        val parts = listOf(about, text).joinToString("") { "--$line\r\nContent-Type: $JSON\r\n\r\n$it\r\n" } + "--$line--"
        call("/upload/drive/v3/files?uploadType=multipart", Body("POST", "multipart/related; boundary=$line", parts))
    }

    /** The newest one, in case two phones made one at the same time. */
    private suspend fun file() =
        decode<Found>(call("/drive/v3/files?spaces=appDataFolder&orderBy=modifiedTime%20desc&pageSize=1&fields=files(id)")).files.firstOrNull()?.id

    private class Body(val method: String, val type: String, val text: String)

    private suspend fun call(path: String, body: Body? = null): String {
        val first = token()
        send(path, body, first)?.let { return it }
        // Google no longer takes this token. A new one helps, unless the user took the access away.
        forget(first)
        return send(path, body, token()) ?: throw IOException("Not logged in")
    }

    /** Null when the token is too old. */
    private suspend fun send(path: String, body: Body?, token: String): String? = withContext(Dispatchers.IO) {
        val connection = URL(base + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 20_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                // Java itself does not know PATCH.
                connection.requestMethod = "POST"
                if (body.method != "POST") connection.setRequestProperty("X-HTTP-Method-Override", body.method)
                connection.setRequestProperty("Content-Type", body.type)
                connection.doOutput = true
                connection.outputStream.use { it.write(body.text.encodeToByteArray()) }
            }
            when (val code = connection.responseCode) {
                in 200..299 -> connection.inputStream.use { it.readBytes().decodeToString() }
                HttpURLConnection.HTTP_UNAUTHORIZED -> null
                else -> throw IOException("Google answered $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    private inline fun <reified T> decode(text: String): T = try {
        json.decodeFromString(text)
    } catch (error: IllegalArgumentException) {
        throw IOException(error)
    }
}
