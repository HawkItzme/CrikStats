package com.crikstats.data

interface PlayerRepository {
    suspend fun getPlayer(): Player
}