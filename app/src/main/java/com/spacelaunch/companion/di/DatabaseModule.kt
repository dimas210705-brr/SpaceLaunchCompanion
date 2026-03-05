package com.spacelaunch.companion.di

import android.content.Context
import androidx.room.Room
import com.spacelaunch.companion.data.local.SpaceLaunchDatabase
import com.spacelaunch.companion.data.local.dao.FavoriteDao
import com.spacelaunch.companion.data.local.dao.LaunchDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpaceLaunchDatabase =
        Room.databaseBuilder(
            context,
            SpaceLaunchDatabase::class.java,
            "space_launch_db"
        ).build()

    @Provides
    fun provideLaunchDao(db: SpaceLaunchDatabase): LaunchDao = db.launchDao()

    @Provides
    fun provideFavoriteDao(db: SpaceLaunchDatabase): FavoriteDao = db.favoriteDao()
}
