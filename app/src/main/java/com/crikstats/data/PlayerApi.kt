package com.crikstats.data

import retrofit2.http.GET

interface PlayerApi {

    @GET("v3/USE_REAL_API")
    suspend fun getPlayer(): Player
}