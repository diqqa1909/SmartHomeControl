package com.example.smarthomecontrol.data.model

data class SmartDevice(

    // Basic information
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val status: String = "OFF",

    // Location
    val floorId: String = "",
    val room: String = "",
    val row: Int = 0,
    val column: Int = 0,

    // Iron safety
    val maxOnDurationSeconds: Long = 0L,
    val turnedOnAt: Long = 0L,

    // Camera
    val mockImageUrl: String = "",

    // Multi-switch
    val switches: Map<String, SwitchChannel> = emptyMap(),

    // Light scheduling
    val scheduleEnabled: Boolean = false,

    val scheduleOnHour: Int = 18,
    val scheduleOnMinute: Int = 0,

    val scheduleOffHour: Int = 23,
    val scheduleOffMinute: Int = 0
)