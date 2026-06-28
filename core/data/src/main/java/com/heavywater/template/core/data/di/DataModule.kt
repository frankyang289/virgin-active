package com.virginactive.core.data.di

import com.virginactive.core.data.repository.AuthRepository
import com.virginactive.core.data.repository.AuthRepositoryImpl
import com.virginactive.core.data.repository.ClassesRepository
import com.virginactive.core.data.repository.ClassesRepositoryImpl
import com.virginactive.core.data.repository.HomeRepository
import com.virginactive.core.data.repository.HomeRepositoryImpl
import com.virginactive.core.data.repository.OfflineFirstUserDataRepository
import com.virginactive.core.data.repository.UserDataRepository
import com.virginactive.core.data.session.SessionTokenProvider
import com.virginactive.core.network.TokenProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindsUserDataRepository(
        impl: OfflineFirstUserDataRepository,
    ): UserDataRepository

    @Binds
    abstract fun bindsTokenProvider(
        impl: SessionTokenProvider,
    ): TokenProvider

    @Binds
    abstract fun bindsAuthRepository(
        impl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    abstract fun bindsHomeRepository(
        impl: HomeRepositoryImpl,
    ): HomeRepository

    @Binds
    abstract fun bindsClassesRepository(
        impl: ClassesRepositoryImpl,
    ): ClassesRepository
}
