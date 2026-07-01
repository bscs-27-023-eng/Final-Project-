package com.echolens.app.di

import com.echolens.app.data.repository.AudioRepositoryImpl
import com.echolens.app.data.repository.EchoRepositoryImpl
import com.echolens.app.data.repository.GeofenceRepositoryImpl
import com.echolens.app.domain.repository.AudioRepository
import com.echolens.app.domain.repository.EchoRepository
import com.echolens.app.domain.repository.GeofenceRepository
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
    abstract fun bindEchoRepository(impl: EchoRepositoryImpl): EchoRepository

    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository

    @Binds
    @Singleton
    abstract fun bindGeofenceRepository(impl: GeofenceRepositoryImpl): GeofenceRepository
}
