package com.spacelaunch.companion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pads")
data class PadEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val wikiUrl: String?,
    val mapUrl: String?,
    val locationName: String?,
    val locationCountryCode: String?
)
