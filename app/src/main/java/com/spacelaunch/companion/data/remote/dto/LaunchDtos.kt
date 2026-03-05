package com.spacelaunch.companion.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LaunchListResponse(
    @Json(name = "count") val count: Int,
    @Json(name = "next") val next: String?,
    @Json(name = "previous") val previous: String?,
    @Json(name = "results") val results: List<LaunchDto>
)

@JsonClass(generateAdapter = true)
data class LaunchDto(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "status") val status: StatusDto?,
    @Json(name = "net") val net: String?,
    @Json(name = "window_start") val windowStart: String?,
    @Json(name = "window_end") val windowEnd: String?,
    @Json(name = "image") val image: String?,
    @Json(name = "launch_service_provider") val launchServiceProvider: AgencyDto?,
    @Json(name = "rocket") val rocket: RocketDto?,
    @Json(name = "mission") val mission: MissionDto?,
    @Json(name = "pad") val pad: PadDto?
)

@JsonClass(generateAdapter = true)
data class StatusDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "abbrev") val abbrev: String?
)

@JsonClass(generateAdapter = true)
data class AgencyDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "type") val type: String?,
    @Json(name = "country_code") val countryCode: String?
)

@JsonClass(generateAdapter = true)
data class RocketDto(
    @Json(name = "id") val id: Int,
    @Json(name = "configuration") val configuration: RocketConfigDto?
)

@JsonClass(generateAdapter = true)
data class RocketConfigDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "family") val family: String?,
    @Json(name = "full_name") val fullName: String?,
    @Json(name = "variant") val variant: String?
)

@JsonClass(generateAdapter = true)
data class MissionDto(
    @Json(name = "id") val id: Int?,
    @Json(name = "name") val name: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "type") val type: String?
)

@JsonClass(generateAdapter = true)
data class PadDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "wiki_url") val wikiUrl: String?,
    @Json(name = "map_url") val mapUrl: String?,
    @Json(name = "location") val location: LocationDto?
)

@JsonClass(generateAdapter = true)
data class LocationDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "country_code") val countryCode: String?
)
