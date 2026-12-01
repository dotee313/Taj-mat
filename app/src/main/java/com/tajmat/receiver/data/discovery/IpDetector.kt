package com.tajmat.receiver.data.discovery

import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Mirrors SuperCast's GetPhoneIpAddr(): enumerates network interfaces (wlan0),
 * returns the first non-loopback IPv4 address.
 */
object IpDetector {
    fun getPhoneIp(): String? {
        return try {
            NetworkInterface.getNetworkInterfaces()?.toList()?.firstNotNullOfOrNull { iface ->
                if (!iface.isUp || iface.isLoopback) return@firstNotNullOfOrNull null
                iface.inetAddresses.toList().firstOrNull { addr ->
                    addr is Inet4Address && !addr.isLoopbackAddress
                }?.hostAddress
            }
        } catch (e: Exception) {
            null
        }
    }
}
