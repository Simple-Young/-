package com.atlantz.debugassist.net.http

import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.HttpURLConnection
import java.net.Socket
import java.net.URL

/** Black-box HTTP tests against a server bound to an ephemeral port. */
class FileServerHttpdTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var root: File
    private lateinit var server: FileServerHttpd
    private var port = 0

    @Before
    fun setUp() {
        root = tmp.newFolder("root")
        server = FileServerHttpd(root, 0)
        server.start(5000)
        port = server.listeningPort
    }

    @After
    fun tearDown() {
        server.stop()
    }

    private class Response(val code: Int, val type: String?, val length: Int, val body: ByteArray)

    private fun get(path: String): Response {
        val conn = URL("http://127.0.0.1:$port$path").openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        val code = conn.responseCode
        val stream = if (code >= 400) conn.errorStream else conn.inputStream
        val body = stream?.use { it.readBytes() } ?: ByteArray(0)
        return Response(code, conn.contentType, conn.contentLength, body)
    }

    /** 原样发出请求行：URL 连接会规范化路径里的 `..` 段，测不到越权访问。 */
    private fun rawStatusLine(path: String): String {
        Socket("127.0.0.1", port).use { socket ->
            socket.soTimeout = 5000
            socket.getOutputStream().write(
                "GET $path HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n".toByteArray(),
            )
            return socket.getInputStream().bufferedReader().use { it.readLine() ?: "" }
        }
    }

    @Test
    fun `serves a file with a fixed content length`() {
        val bytes = ByteArray(3000) { (it % 256).toByte() }
        File(root, "fw.bin").writeBytes(bytes)
        val response = get("/fw.bin")
        assertEquals(200, response.code)
        assertEquals(3000, response.length)
        assertArrayEquals(bytes, response.body)
    }

    @Test
    fun `serves nested files with a guessed mime type`() {
        File(root, "sub").mkdirs()
        File(File(root, "sub"), "a.txt").writeText("hello")
        val response = get("/sub/a.txt")
        assertEquals(200, response.code)
        assertEquals("hello", String(response.body))
        assertTrue(response.type!!, response.type!!.startsWith("text/plain"))
    }

    @Test
    fun `directory listing puts folders first then files case-insensitively`() {
        File(root, "Zeta").mkdirs()
        File(root, "alpha.txt").writeText("ab")
        File(root, "Beta.md").writeText("c")
        val response = get("/")
        assertEquals(200, response.code)
        assertTrue(response.type!!, response.type!!.startsWith("text/html"))
        val html = String(response.body)
        val folder = html.indexOf("<a href=\"/Zeta\">Zeta/</a>")
        val alpha = html.indexOf("<a href=\"/alpha.txt\">alpha.txt</a> (2 B)")
        val beta = html.indexOf("<a href=\"/Beta.md\">Beta.md</a> (1 B)")
        assertTrue(html, folder >= 0 && folder < alpha && alpha < beta)
        assertFalse(html, html.contains("<a href=\"../\">"))

        val sub = String(get("/Zeta").body)
        assertTrue(sub, sub.contains("<a href=\"../\">../</a>"))
    }

    @Test
    fun `missing path is 404`() {
        assertEquals(404, get("/nope.txt").code)
    }

    @Test
    fun `a sibling directory sharing the root prefix is forbidden`() {
        val sibling = File(tmp.root, "root-sibling").apply { mkdirs() }
        File(sibling, "secret.txt").writeText("top secret")
        val status = rawStatusLine("/../root-sibling/secret.txt")
        assertTrue(status, status.startsWith("HTTP/1.1 403"))
    }

    @Test
    fun `parent directory is forbidden`() {
        File(tmp.root, "secret2.txt").writeText("top secret")
        val status = rawStatusLine("/../secret2.txt")
        assertTrue(status, status.startsWith("HTTP/1.1 403"))
    }

    @Test
    fun `percent-encoded dot segments never escape the root`() {
        val sibling = File(tmp.root, "root-sibling").apply { mkdirs() }
        File(sibling, "secret.txt").writeText("top secret")
        val response = get("/%2e%2e/root-sibling/secret.txt")
        assertNotEquals(200, response.code)
        assertFalse(String(response.body).contains("top secret"))
    }
}
