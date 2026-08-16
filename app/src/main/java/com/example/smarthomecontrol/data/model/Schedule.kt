package com.example.smarthomecontrol.data.model

data class Schedule(

    val id: String = "",

    val floorId: String = "",

    val floorName: String = "",

    val deviceId: String = "",

    val deviceName: String = "",

    val onHour: Int = 18,

    val onMinute: Int = 0,

    val offHour: Int = 23,

    val offMinute: Int = 0,

    val enabled: Boolean = true
)