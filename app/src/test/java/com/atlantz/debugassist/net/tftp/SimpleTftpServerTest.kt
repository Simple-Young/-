package com.atlantz.debugassist.net.tftp

import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/** Black-box TFTP tests: a real UDP client against a server bound to an ephemeral port. */
class SimpleTftpServerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var root: File
    private lateinit var server: SimpleTftpServer
    private lateinit var client: DatagramSocket
    private val loopback = InetAddress.getLoopbackAddress()

    @Before
    fun setUp() {
        root = tmp.newFolder("tftp-root")
        server = SimpleTftpServer(root, 0)
        assertTrue(server.start())
        // 不 connect：应答有的来自监听端口，有的来自传输用的临时端口
        client = DatagramSocket().apply { soTimeout = 10_000 }
    }

    @After
    fun tearDown() {
        server.stop()
        client.close()
    }

    companion object {
        private const val OP_RRQ = 1
        private const val OP_WRQ = 2
        private const val OP_DATA = 3
        private const val OP_ACK = 4
    }

    private fun request(op: Int, name: String, mode: String = "octet", vararg options: Pair<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(0); out.write(op)
        out.write(name.toByteArray()); out.write(0)
        out.write(mode.toByteArray()); out.write(0)
        for ((key, value) in options) {
            out.write(key.toByteArray()); out.write(0)
            out.write(value.toByteArray()); out.write(0)
        }
        return out.toByteArray()
    }

    private fun data(block: Int, payload: ByteArray): ByteArray =
        byteArrayOf(0, OP_DATA.toByte(), (block shr 8).toByte(), block.toByte()) + payload

    private fun ack(block: Int): ByteArray =
        byteArrayOf(0, OP_ACK.toByte(), (block shr 8).toByte(), block.toByte())

    private fun sendToServer(pkt: ByteArray) {
        client.send(DatagramPacket(pkt, pkt.size, loopback, server.localPort))
    }

    /** 发到服务器刚才应答用的地址（传输用的临时端口）。 */
    private fun reply(to: DatagramPacket, pkt: ByteArray) {
        client.send(DatagramPacket(pkt, pkt.size, to.address, to.port))
    }

    private fun receive(): DatagramPacket {
        val buf = ByteArray(4096)
        val pkt = DatagramPacket(buf, buf.size)
        client.receive(pkt)
        return pkt
    }

    private fun op(pkt: DatagramPacket): Int =
        ((pkt.data[0].toInt() and 0xFF) shl 8) or (pkt.data[1].toInt() and 0xFF)

    private fun block(pkt: DatagramPacket): Int =
        ((pkt.data[2].toInt() and 0xFF) shl 8) or (pkt.data[3].toInt() and 0xFF)

    private fun body(pkt: DatagramPacket): ByteArray = pkt.data.copyOfRange(4, pkt.length)

    private fun assertError(pkt: DatagramPacket, code: Int) {
        assertEquals(5, op(pkt))
        assertEquals(code, pkt.data[3].toInt() and 0xFF)
    }

    @Test
    fun `rrq serves a small file as one data block`() {
        File(root, "hello.txt").writeText("hello tftp")
        sendToServer(request(OP_RRQ, "hello.txt"))
        val pkt = receive()
        assertEquals(OP_DATA, op(pkt))
        assertEquals(1, block(pkt))
        assertEquals("hello tftp", String(body(pkt)))
        reply(pkt, ack(1))
    }

    @Test
    fun `rrq serves an empty file as a zero-length data block`() {
        File(root, "empty.bin").writeBytes(ByteArray(0))
        sendToServer(request(OP_RRQ, "empty.bin"))
        val pkt = receive()
        assertEquals(OP_DATA, op(pkt))
        assertEquals(0, pkt.length - 4)
        reply(pkt, ack(1))
    }

    @Test
    fun `rrq streams a multi-block file byte for byte`() {
        val payload = ByteArray(1200) { (it % 251).toByte() }
        File(root, "big.bin").writeBytes(payload)
        sendToServer(request(OP_RRQ, "big.bin"))

        val received = ByteArrayOutputStream()
        var expect = 1
        while (true) {
            val pkt = receive()
            assertEquals(OP_DATA, op(pkt))
            assertEquals(expect, block(pkt))
            val chunk = body(pkt)
            received.write(chunk)
            reply(pkt, ack(expect))
            if (chunk.size < 512) break
            expect++
        }
        assertEquals(3, expect) // 512 + 512 + 176
        assertArrayEquals(payload, received.toByteArray())
    }

    @Test
    fun `rrq retransmits the block while the ack is missing`() {
        File(root, "a.txt").writeText("abc")
        sendToServer(request(OP_RRQ, "a.txt"))
        val first = receive()
        assertEquals(1, block(first))
        val again = receive() // 服务器等不到 ACK（2 秒）会重发同一块
        assertEquals(1, block(again))
        assertArrayEquals(body(first), body(again))
        reply(again, ack(1))
    }

    @Test
    fun `wrq receives a file and acks every block`() {
        val payload = ByteArray(600) { (it * 7).toByte() }
        sendToServer(request(OP_WRQ, "up.bin"))
        val first = receive()
        assertEquals(OP_ACK, op(first))
        assertEquals(0, block(first))

        reply(first, data(1, payload.copyOfRange(0, 512)))
        assertEquals(1, block(receive()))
        reply(first, data(2, payload.copyOfRange(512, 600)))
        assertEquals(2, block(receive()))
        assertArrayEquals(payload, File(root, "up.bin").readBytes())
    }

    @Test
    fun `wrq negotiates blksize with an oack`() {
        val payload = ByteArray(1048) { it.toByte() }
        sendToServer(request(OP_WRQ, "up.bin", "octet", "blksize" to "1024"))
        val oack = receive()
        assertEquals(6, op(oack))
        assertEquals("blksize\u00001024\u0000", String(oack.data, 2, oack.length - 2, Charsets.US_ASCII))

        reply(oack, data(1, payload.copyOfRange(0, 1024)))
        assertEquals(1, block(receive()))
        reply(oack, data(2, payload.copyOfRange(1024, 1048)))
        assertEquals(2, block(receive()))
        assertArrayEquals(payload, File(root, "up.bin").readBytes())
    }

    @Test
    fun `out-of-range blksize is ignored`() {
        sendToServer(request(OP_WRQ, "up.bin", "octet", "blksize" to "70000"))
        val pkt = receive()
        assertEquals(OP_ACK, op(pkt))
        assertEquals(0, block(pkt))
    }

    @Test
    fun `rrq for a missing file is file-not-found`() {
        sendToServer(request(OP_RRQ, "nope.bin"))
        assertError(receive(), 1)
    }

    @Test
    fun `dot-dot and dotfile names are access violations`() {
        sendToServer(request(OP_RRQ, ".."))
        assertError(receive(), 2)
        sendToServer(request(OP_RRQ, ".hidden"))
        assertError(receive(), 2)
    }

    @Test
    fun `a path pointing outside the root is resolved inside the root`() {
        File(tmp.root, "outside.txt").writeText("secret")
        sendToServer(request(OP_RRQ, "../../outside.txt"))
        assertError(receive(), 1)
        sendToServer(request(OP_RRQ, "..\\..\\outside.txt"))
        assertError(receive(), 1)
    }

    @Test
    fun `only octet and netascii modes are accepted`() {
        File(root, "a.txt").writeText("abc")
        sendToServer(request(OP_RRQ, "a.txt", mode = "mail"))
        assertError(receive(), 4)
        sendToServer(request(OP_RRQ, "a.txt", mode = "netascii"))
        val pkt = receive()
        assertEquals(OP_DATA, op(pkt))
        reply(pkt, ack(1))
    }

    @Test
    fun `unexpected opcode on the listener gets an illegal-operation error`() {
        sendToServer(data(1, "x".toByteArray()))
        assertError(receive(), 4)
        sendToServer(ack(1))
        assertError(receive(), 4)
    }
}
