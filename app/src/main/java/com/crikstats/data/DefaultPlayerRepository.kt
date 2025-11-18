package com.crikstats.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultPlayerRepository @Inject constructor(
    private val api: PlayerApi
) : PlayerRepository{

    override suspend fun getPlayer(): Player = withContext(Dispatchers.IO) {
        try {
            api.getPlayer()
        } catch (t: Throwable) {
            Player(name = "Virat Kohli", matches = 253, average = 57.8)
        }
    }
}