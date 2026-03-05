package com.spacelaunch.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rockets")
data class RocketEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val family: String?,
    val fullName: String?,
    val variant: String?
)
