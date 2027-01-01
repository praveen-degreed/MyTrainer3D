package app.fitness.core.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppReleaseTest {
    private val sha = "a".repeat(64)
    private fun asset(name: String, digest: String? = "\"sha256:$sha\"") =
        """{"name": "$name", "size": 5, "digest": $digest, "browser_download_url": "https://x/$name", "state": "uploaded"}"""

    private fun answer(vararg assets: String) =
        """{"tag_name": "v0.2.0", "body": "New planner\r\n\r\n- Plan your week\r\n- 12 templates", "assets": [${assets.joinToString()}], "id": 1}"""

    @Test
    fun `each kind of app gets its own file`() {
        val both = answer(asset("MyTrainer3D-0.2.0-small.apk"), asset("MyTrainer3D-0.2.0.apk"))
        assertEquals(AppRelease("0.2.0", "https://x/MyTrainer3D-0.2.0.apk", 5, sha, listOf("Plan your week", "12 templates")), parseRelease(both, small = false))
        assertEquals("https://x/MyTrainer3D-0.2.0-small.apk", parseRelease(both, small = true)?.url)
    }

    @Test
    fun `a release without a file that can be checked offers nothing`() {
        assertNull(parseRelease(answer(), small = false))
        assertNull(parseRelease(answer(asset("MyTrainer3D-0.2.0.apk")), small = true))
        assertNull(parseRelease(answer(asset("MyTrainer3D-0.2.0.apk", "null")), small = false))
    }

    @Test
    fun `versions are compared as numbers`() {
        assertTrue(isNewer("0.10.0", "0.9.9"))
        assertTrue(isNewer("1.0.0", "0.9.9"))
        assertFalse(isNewer("0.2.0", "0.2.0"))
        assertFalse(isNewer("0.1.9", "0.2.0"))
        assertFalse(isNewer("0.3.0-beta", "0.2.0"))
    }
}
