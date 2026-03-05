package com.spacelaunch.companion.domain.model

data class Launch(
    val id: String,
    val name: String,
    val statusName: String,
    val statusAbbrev: String,
    val net: String,
    val windowStart: String,
    val windowEnd: String,
    val imageUrl: String?,
    val mission: Mission?,
    val agency: Agency?,
    val rocket: Rocket?,
    val pad: Pad?,
    val isFavorite: Boolean = false
)

data class Mission(
    val name: String,
    val description: String,
    val type: String
)

data class Agency(
    val id: Int,
    val name: String,
    val type: String,
    val countryCode: String
)

data class Rocket(
    val id: Int,
    val name: String,
    val family: String,
    val fullName: String,
    val variant: String
)

data class Pad(
    val id: Int,
    val name: String,
    val wikiUrl: String?,
    val mapUrl: String?,
    val locationName: String,
    val locationCountryCode: String
)
