package com.atlantz.debugassist.net.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanScannerTest {

    private val scanner = LanScanner()

    private fun device(vararg ports: Int, mac: String? = null, router: Boolean = false) = ScannedDevice(
        ip = "192.168.1.10",
        openPorts = ports.map { PortInfo(it, "p$it") },
        mac = mac,
        isRouter = router,
    )

    @Test
    fun `subnet hosts skip self, network and broadcast addresses`() {
        val hosts = scanner.subnetHosts("192.168.110.68")
        assertEquals(253, hosts.size)
        assertEquals("192.168.110.1", hosts.first())
        assertEquals("192.168.110.254", hosts.last())
        assertFalse(hosts.contains("192.168.110.68"))
        assertFalse(hosts.contains("192.168.110.0"))
        assertFalse(hosts.contains("192.168.110.255"))
    }

    @Test
    fun `malformed ip yields no hosts`() {
        assertTrue(scanner.subnetHosts("10.0.2").isEmpty())
        assertTrue(scanner.subnetHosts("not-an-ip").isEmpty())
    }

    @Test
    fun `device type follows the port fingerprint`() {
        assertEquals("zigbee中枢网关", device(22, 1883).deviceType)
        assertEquals("plc中枢网关", device(23, 1883).deviceType)
        assertEquals("SSH 设备", device(22).deviceType)
        assertEquals("Telnet 设备", device(80, 23).deviceType)
        assertEquals("MQTT 服务", device(1883).deviceType)
        assertEquals("网络设备", device(80, 8080).deviceType)
        assertEquals("路由器", device(80, router = true).deviceType)
    }

    @Test
    fun `label is the first port label or the ip`() {
        assertEquals("SSH", ScannedDevice("1.2.3.4", listOf(PortInfo(22, "SSH"))).label)
        assertEquals("1.2.3.4", ScannedDevice("1.2.3.4", emptyList()).label)
    }

    @Test
    fun `scan page shows routers, gateways and known mac prefixes only`() {
        assertTrue(LanScanner.visible(device(80, router = true)))
        assertTrue(LanScanner.visible(device(22, 1883)))
        assertTrue(LanScanner.visible(device(23, 1883)))
        assertTrue(LanScanner.visible(device(22, mac = "4C:5A:00:1D:EF:70")))
        assertTrue(LanScanner.visible(device(80, mac = "c4:98:94:00:00:01")))
        assertFalse(LanScanner.visible(device(22, mac = "AA:BB:CC:00:00:01")))
        assertFalse(LanScanner.visible(device(22)))
    }
}
