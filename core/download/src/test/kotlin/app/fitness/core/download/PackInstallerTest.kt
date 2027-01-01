package app.fitness.core.download

import kotlinx.coroutines.test.runTest
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import mockwebserver3.SocketEffect
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PackInstallerTest {
    @get:Rule
    val files = TemporaryFolder()
    private val server = MockWebServer()
    private val one = zip("clips/a.bin" to "aaaa")
    private val two = zip("clips/b.bin" to "bbbb")
    private val served = mutableMapOf("one.zip" to one, "two.zip" to two)
    private val ranges = mutableListOf<String?>()
    private var ranged = true
    private var drops = 0

    @Before
    fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val range = request.headers["Range"].also { ranges += it }
                val body = served[request.url.pathSegments.last()] ?: return MockResponse(404)
                if (drops-- > 0) {
                    val cut = range?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
                    return MockResponse.Builder().code(if (range == null) 200 else 206).body(Buffer().write(body, cut, body.size - cut))
                        .onResponseBody(SocketEffect.ShutdownConnection).build()
                }
                if (range == null || !ranged) return MockResponse.Builder().body(Buffer().write(body)).build()
                val from = range.removePrefix("bytes=").removeSuffix("-").toInt()
                return MockResponse.Builder().code(206).body(Buffer().write(body, from, body.size - from)).build()
            }
        }
        server.start()
    }

    @After
    fun stop() = server.close()

    @Test
    fun `installs every pack and then needs no network`() = runTest {
        val installer = installer()
        val progress = mutableListOf<Long>()
        installer.install { progress += it }
        assertTrue(installer.isComplete)
        assertEquals("aaaa", text("clips/a.bin"))
        assertEquals("bbbb", text("clips/b.bin"))
        assertEquals(installer.totalBytes, progress.last())
        assertEquals(progress.sorted(), progress)

        ranges.clear()
        installer().install {}
        assertEquals(emptyList<String?>(), ranges)
    }

    @Test
    fun `carries on from a partly downloaded pack`() = runTest {
        partial(one.copyOf(10))
        assertEquals(10L, installer().doneBytes)
        installer().install {}
        assertEquals("bytes=10-", ranges.first())
        assertEquals("aaaa", text("clips/a.bin"))
    }

    @Test
    fun `tries again by itself when the connection drops`() = runTest {
        drops = 3
        installer().install {}
        assertTrue(installer().isComplete)
        assertEquals("aaaa", text("clips/a.bin"))
    }

    @Test
    fun `starts again when the server ignores the range`() = runTest {
        ranged = false
        partial(one.copyOf(10))
        installer().install {}
        assertEquals("aaaa", text("clips/a.bin"))
    }

    @Test
    fun `refuses a damaged pack and keeps the finished ones`() = runTest {
        served["two.zip"] = two.copyOf().also { it[5] = (it[5] + 1).toByte() }
        assertTrue(runCatching { installer().install {} }.exceptionOrNull() is IOException)
        assertFalse(installer().isComplete)
        assertEquals("aaaa", text("clips/a.bin"))
        assertFalse(files.root.resolve("3d/clips/b.bin").exists())

        served["two.zip"] = two
        ranges.clear()
        installer().install {}
        assertEquals(1, ranges.size)
        assertTrue(installer().isComplete)
    }

    @Test
    fun `reports a missing file as a failure`() = runTest {
        served.remove("two.zip")
        assertTrue(runCatching { installer().install {} }.exceptionOrNull() is IOException)
    }

    @Test
    fun `never writes outside its folder`() {
        served["one.zip"] = zip("../evil.txt" to "x")
        assertThrows(IOException::class.java) { runTest { installer(served.getValue("one.zip")).install {} } }
        assertFalse(files.root.resolve("evil.txt").exists())
    }

    private fun installer(first: ByteArray = one) = PackInstaller(
        listOf(pack("one.zip", first), pack("two.zip", two)), server.url("/3d/").toString(),
        files.root.resolve("3d"), files.root.resolve("part"),
    )

    private fun pack(name: String, bytes: ByteArray) = Pack(
        name, bytes.size.toLong(), 4, MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) },
    )

    private fun partial(bytes: ByteArray) = files.newFolder("part").resolve("one.zip.part").writeBytes(bytes)
    private fun text(path: String) = files.root.resolve("3d/$path").readText()

    private fun zip(vararg entries: Pair<String, String>) = ByteArrayOutputStream().also { out ->
        ZipOutputStream(out).use { zip ->
            for ((name, text) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
            }
        }
    }.toByteArray()
}
