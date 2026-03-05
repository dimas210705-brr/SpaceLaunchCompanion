package com.spacelaunch.companion.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.spacelaunch.companion.data.local.dao.FavoriteDao
import com.spacelaunch.companion.data.local.dao.LaunchDao
import com.spacelaunch.companion.data.local.entity.AgencyEntity
import com.spacelaunch.companion.data.local.entity.FavoriteEntity
import com.spacelaunch.companion.data.local.entity.LaunchEntity
import com.spacelaunch.companion.data.local.entity.PadEntity
import com.spacelaunch.companion.data.local.entity.RocketEntity

@Database(
    entities = [
        LaunchEntity::class,
        AgencyEntity::class,
        RocketEntity::class,
        PadEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SpaceLaunchDatabase : RoomDatabase() {
    abstract fun launchDao(): LaunchDao
    abstract fun favoriteDao(): FavoriteDao
}
