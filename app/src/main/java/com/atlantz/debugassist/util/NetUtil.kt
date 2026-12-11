package com.atlantz.debugassist.util

import java.net.NetworkInterface
import java.util.Collections

object NetUtil {

    /** Enumerate non-loopback IPv4 addresses of this device (no location permission needed). */
    fun localIpv4Addresses(): List<String> {
        val result = mutableListOf<String>()
        try {
            for (nif in Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nif.isUp || nif.isLoopback) continue
                for (addr in nif.inetAddresses) {
                    if (!addr.isLoopbackAddress && addr.address.size == 4) {
                        result.add(addr.hostAddress ?: continue)
                    }
                }
            }
        } catch (_: Exception) {
        }
        return result.distinct()
    }

    fun isPortValid(port: Int): Boolean = port in 1..65535
}
