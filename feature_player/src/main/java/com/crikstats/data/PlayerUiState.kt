package com.crikstats.data

data class PlayerUiState(
    val name: String? = null,
    val matches: Int? = null,
    val average: Double? = null,
    val loading: Boolean = true,
    val error: String? = null
)