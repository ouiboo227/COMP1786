package com.huy.mhike

data class Observation(
    val id: Int = 0,
    val hikeId: Int,
    val observation: String,
    val time: String,
    val comments: String = ""
)