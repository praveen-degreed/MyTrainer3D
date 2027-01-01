package app.fitness.core.download

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A version on GitHub. [notes] has one line for each change. */
@Serializable
data class AppRelease(val version: String, val url: String, val bytes: Long, val sha256: String, val notes: List<String>)

@Serializable
private class GitHubRelease(@SerialName("tag_name") val tag: String, val body: String? = null, val assets: List<Asset> = emptyList()) {
    @Serializable
    class Asset(val name: String, val size: Long, val digest: String? = null, @SerialName("browser_download_url") val url: String)
}

private val json = Json { ignoreUnknownKeys = true }

/** Reads GitHub's answer. Null when the release has no file for this kind of app yet, or one that cannot be checked. */
internal fun parseRelease(answer: String, small: Boolean): AppRelease? {
    val release = json.decodeFromString<GitHubRelease>(answer)
    val version = release.tag.removePrefix("v")
    val file = release.assets.find { it.name == "MyTrainer3D-$version${if (small) "-small" else ""}.apk" } ?: return null
    val sha256 = file.digest?.removePrefix("sha256:")?.takeIf { it.length == 64 } ?: return null
    val notes = release.body.orEmpty().lines().filter { it.startsWith("- ") }.map { it.drop(2).trim() }
    return AppRelease(version, file.url, file.size, sha256, notes)
}

/** False when one of them is not a plain version such as 1.10.0. */
internal fun isNewer(version: String, than: String): Boolean {
    val (a, b) = listOf(version, than).map { text -> text.split(".").map { it.toIntOrNull() ?: return false } }
    if (a.size != 3 || b.size != 3) return false
    return a.zip(b).firstOrNull { (x, y) -> x != y }?.let { (x, y) -> x > y } ?: false
}
