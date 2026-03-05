package com.spacelaunch.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val launchId: String,
    val addedAt: Long = System.currentTimeMillis()
)
