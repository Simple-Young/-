package com.atlantz.debugassist.net.router

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiWifiClientTest {

    @Test
    fun `device type by mac prefix`() {
        assertEquals("3.5寸屏", MiWifiClient.deviceTypeOfMac("2c:57:2c:aa:bb:cc"))
        assertEquals("PLC中枢网关(有线)", MiWifiClient.deviceTypeOfMac("4C:5A:00:1D:EF:70"))
        assertEquals("PLC中枢网关(无线)", MiWifiClient.deviceTypeOfMac("1020BA000000"))
        assertEquals("zigbee中枢网关", MiWifiClient.deviceTypeOfMac("C49894000000"))
        assertEquals("", MiWifiClient.deviceTypeOfMac("AA:BB:CC:00:00:01"))
    }

    @Test
    fun `device list is parsed with every ip and the connection type`() {
        val resp = """
            {"code":0,"list":[
              {"mac":"aa:bb:cc:dd:ee:01","name":"网关","type":0,
               "ip":[{"ip":"192.168.31.10"},{"ip":"192.168.31.11"},{"ip":""}]},
              {"mac":"AA:BB:CC:DD:EE:02","name":"","type":2,"ip":"192.168.31.12"},
              {"mac":"AA:BB:CC:DD:EE:03","name":"x","type":1,"ip":"192.168.31.13"},
              {"mac":"AA:BB:CC:DD:EE:04","name":"y","type":7,"ip":"192.168.31.14"}]}
        """.trimIndent()

        val devices = MiWifiClient.parseDevices(resp)

        assertEquals(4, devices.size)
        assertEquals(MiWifiClient.RouterDevice("AA:BB:CC:DD:EE:01", listOf("192.168.31.10", "192.168.31.11"), "网关", "有线"), devices[0])
        assertEquals(MiWifiClient.RouterDevice("AA:BB:CC:DD:EE:02", listOf("192.168.31.12"), "AA:BB:CC:DD:EE:02", "5G"), devices[1])
        assertEquals("2.4G", devices[2].conn)
        assertEquals("", devices[3].conn)
    }

    @Test
    fun `entries without a mac are dropped`() {
        val devices = MiWifiClient.parseDevices("""{"list":[{"mac":"","ip":"1.1.1.1"}]}""")
        assertTrue(devices.isEmpty())
    }

    @Test
    fun `malformed or empty response yields no devices`() {
        assertTrue(MiWifiClient.parseDevices("not json").isEmpty())
        assertTrue(MiWifiClient.parseDevices("""{"code":401,"msg":"Invalid token"}""").isEmpty())
    }
}
