package com.tajmat.receiver.domain.model

/**
 * DLNA device model borrowed from SuperCast (deviceName, deviceIP, port, version, sn, ccode).
 */
data class Device(
    val deviceName: String,
    val deviceIP: String,
    val port: Int = 8000,
    val version: String = "1.0",
    val sn: String = "",
    val ccode: String = "",
) {
    fun toJson(): String =
        """{"deviceName":"$deviceName","deviceIP":"$deviceIP","port":$port,"version":"$version","sn":"$sn","ccode":"$ccode"}"""
}
