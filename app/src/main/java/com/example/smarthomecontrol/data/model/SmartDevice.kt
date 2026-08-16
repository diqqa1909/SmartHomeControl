package com.example.smarthomecontrol.data.model

data class SmartDevice(

    // Basic information
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val status: String = "OFF",

    // Location information
    val floorId: String = "",
    val room: String = "",
    val row: Int = 0,
    val column: Int = 0,

    // Safety-device information
    val maxOnDurationSeconds: Long = 0L,
    val turnedOnAt: Long = 0L,

    // Camera information
    val mockImageUrl: String = "",

    // Multi-switch information
    val switches: Map<String, SwitchChannel> = emptyMap()
)