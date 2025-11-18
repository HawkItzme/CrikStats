package com.crikstats.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Player(
    val name: String,
    val matches: Int,
    val average: Double
)
