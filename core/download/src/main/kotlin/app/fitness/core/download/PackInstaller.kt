package app.fitness.core.download

import kotlinx.serialization.Serializable
import java.io.File
import java.io.IOException
import java.util.zip.ZipFile

@Serializable
internal data class Pack(val file: String, val bytes: Long, val unpackedBytes: Long, val sha256: String)

@Serializable
internal data class PackList(val packs: List<Pack>)

/** Puts the packs into [folder]. A finished pack leaves a marker, and a partly downloaded one stays in [temporary]. */
internal class PackInstaller(private val packs: List<Pack>, private val baseUrl: String, private val folder: File, private val temporary: File) {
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
            val others = doneBytes - part.length()
            FileDownload(baseUrl + pack.file, pack.bytes, pack.sha256, part).run { onProgress(others + it) }
            unpack(part)
            marker(pack).createNewFile()
            part.delete()
            onProgress(doneBytes)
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
}
