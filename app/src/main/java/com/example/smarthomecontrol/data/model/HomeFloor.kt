package com.example.smarthomecontrol.data.model

data class HomeFloor(
    val id: String = "",
    val name: String = "",
    val level: Int = 0,
    val rows: Int = 8,
    val columns: Int = 8
)