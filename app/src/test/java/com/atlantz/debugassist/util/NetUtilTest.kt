package com.atlantz.debugassist.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NetUtilTest {

    @Test
    fun `port must be in 1 to 65535`() {
        assertFalse(NetUtil.isPortValid(0))
        assertFalse(NetUtil.isPortValid(-1))
        assertFalse(NetUtil.isPortValid(65536))
        assertEquals(true, NetUtil.isPortValid(1))
        assertEquals(true, NetUtil.isPortValid(1069))
        assertEquals(true, NetUtil.isPortValid(65535))
    }

    @Test
    fun `local addresses never include loopback`() {
        val addresses = NetUtil.localIpv4Addresses()
        addresses.forEach { assertFalse(it, it.startsWith("127.")) }
    }
}
