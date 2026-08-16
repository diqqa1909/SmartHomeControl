package com.example.smarthomecontrol.data.model

data class SafetyAlert(
    val id: String = "",
    val type: String = "",
    val severity: String = "",
    val deviceId: String = "",
    val deviceName: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0L,
    val read: Boolean = false
)