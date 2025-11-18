package com.crikstats.di

import com.crikstats.data.DefaultPlayerRepository
import com.crikstats.data.PlayerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPlayerRepository(
        defaultRepo: DefaultPlayerRepository
    ): PlayerRepository

}