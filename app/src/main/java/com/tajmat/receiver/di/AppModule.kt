package com.tajmat.receiver.di

import com.tajmat.receiver.data.media.PlaybackRepositoryImpl
import com.tajmat.receiver.data.media.PlayerController
import com.tajmat.receiver.domain.repository.PlaybackRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaybackModule {
    @Binds
    @Singleton
    abstract fun bindPlaybackRepository(impl: PlaybackRepositoryImpl): PlaybackRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // PlayerController is @Singleton @Inject constructor; nothing extra needed.
}
