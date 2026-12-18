package com.atlantz.debugassist.net.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GatewayDiscoveryTest {

    @Test
    fun `zigbee gateway is ssh plus mqtt`() {
        assertEquals(GwType.ZIGBEE, gwTypeOfPorts(setOf(22, 1883, 8080)))
        assertEquals(GwType.ZIGBEE, gwTypeOfPorts(setOf(1883, 22)))
    }

    @Test
    fun `plc gateway is telnet plus mqtt`() {
        assertEquals(GwType.PLC, gwTypeOfPorts(setOf(23, 1883)))
    }

    @Test
    fun `anything else is generic`() {
        assertEquals(GwType.GENERIC, gwTypeOfPorts(setOf(22)))
        assertEquals(GwType.GENERIC, gwTypeOfPorts(setOf(23, 8080)))
        assertEquals(GwType.GENERIC, gwTypeOfPorts(emptySet()))
    }

    private val heartbeat = """
        {"version":"2.0","messageType":"heartbeat","vendor":"rexense","data":[
          {"model":"zhiju.gateway.rg002","deviceId":"dev-1","code":"broadcast",
           "value":{"ip_address":"192.168.1.50","mac_address":"4C:5A:00:1D:EF:70",
                    "http_port":8080,"mqtt_port":1883,"ota_version":"2.5.11"}}]}
    """.trimIndent()

    @Test
    fun `heartbeat packet fills in gateway info`() {
        val discovery = GatewayDiscovery()
        discovery.handlePacket(heartbeat, "10.0.0.9")

        val gw = discovery.gateways.value["192.168.1.50"]!!
        assertEquals("zhiju.gateway.rg002", gw.model)
        assertEquals("dev-1", gw.deviceId)
        assertEquals("4C:5A:00:1D:EF:70", gw.mac)
        assertEquals(8080, gw.httpPort)
        assertEquals(1883, gw.mqttPort)
        assertEquals("2.5.11", gw.otaVersion)
    }

    @Test
    fun `missing address and ports fall back to the sender`() {
        val discovery = GatewayDiscovery()
        discovery.handlePacket(
            """{"messageType":"heartbeat","data":[
                {"model":"m","deviceId":"d","code":"broadcast","value":{"mac_address":"AA"}}]}""",
            "10.0.0.7",
        )
        val gw = discovery.gateways.value["10.0.0.7"]!!
        assertEquals(8080, gw.httpPort)
        assertEquals(1883, gw.mqttPort)
        assertEquals("", gw.otaVersion)
    }

    @Test
    fun `non heartbeat and non broadcast packets are ignored`() {
        val discovery = GatewayDiscovery()
        discovery.handlePacket(heartbeat.replace("\"heartbeat\"", "\"response\""), "10.0.0.1")
        discovery.handlePacket(heartbeat.replace("\"broadcast\"", "\"reply\""), "10.0.0.1")
        assertTrue(discovery.gateways.value.isEmpty())
    }

    @Test
    fun `every broadcast item of a packet is registered`() {
        val discovery = GatewayDiscovery()
        val item = """{"model":"m","deviceId":"d","code":"broadcast","value":{"ip_address":"%s"}}"""
        discovery.handlePacket(
            """{"messageType":"heartbeat","data":[$item, $item]}""".format("10.0.0.2", "10.0.0.3"),
            "10.0.0.1",
        )
        assertEquals(setOf("10.0.0.2", "10.0.0.3"), discovery.gateways.value.keys)
    }

    @Test
    fun `malformed packet does not throw`() {
        val discovery = GatewayDiscovery()
        discovery.handlePacket("this is not json", "10.0.0.1")
        discovery.handlePacket("{\"messageType\":\"heartbeat\",\"data\":42}", "10.0.0.1")
        assertTrue(discovery.gateways.value.isEmpty())
    }

    @Test
    fun `raw packets are trimmed and capped`() {
        val discovery = GatewayDiscovery()
        repeat(205) { discovery.handlePacket("x".repeat(500), "10.0.0.1") }
        val raw = discovery.rawPackets.value
        assertEquals(200, raw.size)
        assertEquals(1 + "HH:mm:ss".length + 2 + 400, raw.last().length)
    }
}
