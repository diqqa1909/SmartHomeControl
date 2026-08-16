package com.example.smarthomecontrol.data.model

data class UsageRecord(
    val id: String = "",
    val deviceId: String = "",
    val deviceName: String = "",
    val deviceType: String = "",
    val action: String = "",
    val details: String = "",
    val source: String = "REALTIME_DATABASE",
    val timestamp: Long = 0L
)