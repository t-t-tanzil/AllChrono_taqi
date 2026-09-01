package com.allchrono.di

import com.allchrono.data.repository.WatchRepositoryImpl
import com.allchrono.domain.repository.WatchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindWatchRepository(impl: WatchRepositoryImpl): WatchRepository
}
