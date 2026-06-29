package com.example.compose_news_app.di

import com.example.compose_news_app.data.repository.NewsRepositoryImpl
import com.example.compose_news_app.domain.repository.NewsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the Domain interface to its Data-layer implementation.
 * This is the seam that lets Domain stay free of Retrofit / Room.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        impl: NewsRepositoryImpl
    ): NewsRepository
}
