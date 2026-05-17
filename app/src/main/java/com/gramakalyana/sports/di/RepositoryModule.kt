package com.gramakalyana.sports.di

import com.gramakalyana.sports.data.repository.AuthRepository
import com.gramakalyana.sports.data.repository.AuthRepositoryImpl
import com.gramakalyana.sports.data.repository.SportsRepository
import com.gramakalyana.sports.data.repository.SportsRepositoryImpl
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
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSportsRepository(
        sportsRepositoryImpl: SportsRepositoryImpl
    ): SportsRepository
}
