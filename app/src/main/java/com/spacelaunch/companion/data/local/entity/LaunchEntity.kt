package com.spacelaunch.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "launches")
data class LaunchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val statusName: String?,
    val statusAbbrev: String?,
    val net: String?,
    val windowStart: String?,
    val windowEnd: String?,
    val imageUrl: String?,
    val missionName: String?,
    val missionDescription: String?,
    val missionType: String?,
    val agencyId: Int?,
    val rocketConfigId: Int?,
    val padId: Int?,
    val cachedAt: Long = System.currentTimeMillis()
)
