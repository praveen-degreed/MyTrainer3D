package app.fitness.core.google

import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class GoogleWebTest {
    private val server = MockWebServer()
    private val forgotten = mutableListOf<String>()
    private var tokens = 0
    private lateinit var web: GoogleWeb

    private fun answer(body: String, code: Int = 200) = server.enqueue(MockResponse(code = code, body = body))

    @Before
    fun start() {
        server.start()
        web = GoogleWeb({ "token${++tokens}" }, server.url("").toString().removeSuffix("/")) { forgotten += it }
    }

    @After
    fun stop() = server.close()

    @Test
    fun `it reads the first name`() = runBlocking {
        answer("""{"sub":"1","name":"Asha Rao","given_name":"Asha"}""")
        assertEquals("Asha", web.name())
        assertEquals("Bearer token1", server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `without a file there is nothing to read`() = runBlocking {
        answer("""{"files":[]}""")
        assertNull(web.read())
        assertTrue(server.takeRequest().target.contains("spaces=appDataFolder"))
    }

    @Test
    fun `the first backup makes a file in the hidden folder`() = runBlocking {
        answer("""{"files":[]}""")
        answer("""{"id":"a"}""")
        web.write("""{"name":"இட்லி"}""")
        server.takeRequest()
        val sent = server.takeRequest()
        assertEquals("POST", sent.method)
        assertNull(sent.headers["X-HTTP-Method-Override"])
        val body = sent.body!!.utf8()
        assertTrue(body.contains(""""parents":["appDataFolder"]"""))
        assertTrue(body.contains("""{"name":"இட்லி"}"""))
    }

    @Test
    fun `the next backup replaces that file`() = runBlocking {
        answer("""{"files":[{"id":"a"}]}""")
        answer("{}")
        web.write("new")
        server.takeRequest()
        val sent = server.takeRequest()
        assertEquals("/upload/drive/v3/files/a?uploadType=media", sent.target)
        assertEquals("PATCH", sent.headers["X-HTTP-Method-Override"])
        assertEquals("new", sent.body!!.utf8())
    }

    @Test
    fun `an old token is replaced once`() = runBlocking {
        answer("", 401)
        answer("""{"given_name":"Asha"}""")
        assertEquals("Asha", web.name())
        assertEquals(listOf("token1"), forgotten)
        answer("", 401)
        answer("", 401)
        assertThrows(IOException::class.java) { runBlocking { web.name() } }
        Unit
    }

    @Test
    fun `a problem at Google is never taken for a missing backup`() {
        answer("", 503)
        assertThrows(IOException::class.java) { runBlocking { web.read() } }
        answer("<html>log in to this Wi-Fi</html>")
        assertThrows(IOException::class.java) { runBlocking { web.read() } }
    }
}
