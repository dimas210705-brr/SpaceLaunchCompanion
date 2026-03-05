package com.spacelaunch.companion.di

import com.spacelaunch.companion.data.repository.LaunchRepositoryImpl
import com.spacelaunch.companion.domain.repository.LaunchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindLaunchRepository(impl: LaunchRepositoryImpl): LaunchRepository
}
