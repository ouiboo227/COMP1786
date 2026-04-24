package com.huy.mhike

data class Hike(
    val id: Int = 0,
    val name: String,
    val location: String,
    val date: String,
    val parking: String,
    val length: Double,
    val difficulty: String,
    val description: String = "",
    val estimatedDuration: String = "",
    val trailType: String = ""
) : java.io.Serializable