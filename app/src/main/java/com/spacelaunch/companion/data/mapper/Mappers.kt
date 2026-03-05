package com.spacelaunch.companion.data.mapper

import com.spacelaunch.companion.data.local.entity.AgencyEntity
import com.spacelaunch.companion.data.local.entity.LaunchEntity
import com.spacelaunch.companion.data.local.entity.PadEntity
import com.spacelaunch.companion.data.local.entity.RocketEntity
import com.spacelaunch.companion.data.remote.dto.LaunchDto
import com.spacelaunch.companion.domain.model.Agency
import com.spacelaunch.companion.domain.model.Launch
import com.spacelaunch.companion.domain.model.Mission
import com.spacelaunch.companion.domain.model.Pad
import com.spacelaunch.companion.domain.model.Rocket

fun LaunchDto.toLaunchEntity(): LaunchEntity = LaunchEntity(
    id = id,
    name = name,
    statusName = status?.name,
    statusAbbrev = status?.abbrev,
    net = net,
    windowStart = windowStart,
    windowEnd = windowEnd,
    imageUrl = image,
    missionName = mission?.name,
    missionDescription = mission?.description,
    missionType = mission?.type,
    agencyId = launchServiceProvider?.id,
    rocketConfigId = rocket?.configuration?.id,
    padId = pad?.id
)

fun LaunchDto.toAgencyEntity(): AgencyEntity? {
    val provider = launchServiceProvider ?: return null
    return AgencyEntity(
        id = provider.id,
        name = provider.name ?: "Неизвестно",
        type = provider.type,
        countryCode = provider.countryCode
    )
}

fun LaunchDto.toRocketEntity(): RocketEntity? {
    val config = rocket?.configuration ?: return null
    return RocketEntity(
        id = config.id,
        name = config.name ?: "Неизвестно",
        family = config.family,
        fullName = config.fullName,
        variant = config.variant
    )
}

fun LaunchDto.toPadEntity(): PadEntity? {
    val p = pad ?: return null
    return PadEntity(
        id = p.id,
        name = p.name ?: "Неизвестно",
        wikiUrl = p.wikiUrl,
        mapUrl = p.mapUrl,
        locationName = p.location?.name,
        locationCountryCode = p.location?.countryCode
    )
}

fun LaunchEntity.toDomain(
    agency: AgencyEntity?,
    rocket: RocketEntity?,
    pad: PadEntity?,
    isFavorite: Boolean = false
): Launch = Launch(
    id = id,
    name = name,
    statusName = statusName ?: "Неизвестно",
    statusAbbrev = statusAbbrev ?: "UNK",
    net = net ?: "",
    windowStart = windowStart ?: "",
    windowEnd = windowEnd ?: "",
    imageUrl = imageUrl,
    mission = if (missionName != null) Mission(
        name = missionName,
        description = missionDescription ?: "",
        type = missionType ?: ""
    ) else null,
    agency = agency?.toDomain(),
    rocket = rocket?.toDomain(),
    pad = pad?.toDomain(),
    isFavorite = isFavorite
)

fun AgencyEntity.toDomain(): Agency = Agency(
    id = id,
    name = name,
    type = type ?: "",
    countryCode = countryCode ?: ""
)

fun RocketEntity.toDomain(): Rocket = Rocket(
    id = id,
    name = name,
    family = family ?: "",
    fullName = fullName ?: name,
    variant = variant ?: ""
)

fun PadEntity.toDomain(): Pad = Pad(
    id = id,
    name = name,
    wikiUrl = wikiUrl,
    mapUrl = mapUrl,
    locationName = locationName ?: "Неизвестно",
    locationCountryCode = locationCountryCode ?: ""
)

fun LaunchDto.toDomain(isFavorite: Boolean = false): Launch = Launch(
    id = id,
    name = name,
    statusName = status?.name ?: "Неизвестно",
    statusAbbrev = status?.abbrev ?: "UNK",
    net = net ?: "",
    windowStart = windowStart ?: "",
    windowEnd = windowEnd ?: "",
    imageUrl = image,
    mission = if (mission != null) Mission(
        name = mission.name ?: "",
        description = mission.description ?: "",
        type = mission.type ?: ""
    ) else null,
    agency = launchServiceProvider?.let {
        Agency(
            id = it.id,
            name = it.name ?: "Неизвестно",
            type = it.type ?: "",
            countryCode = it.countryCode ?: ""
        )
    },
    rocket = rocket?.configuration?.let {
        Rocket(
            id = it.id,
            name = it.name ?: "Неизвестно",
            family = it.family ?: "",
            fullName = it.fullName ?: it.name ?: "Неизвестно",
            variant = it.variant ?: ""
        )
    },
    pad = pad?.let {
        Pad(
            id = it.id,
            name = it.name ?: "Неизвестно",
            wikiUrl = it.wikiUrl,
            mapUrl = it.mapUrl,
            locationName = it.location?.name ?: "Неизвестно",
            locationCountryCode = it.location?.countryCode ?: ""
        )
    },
    isFavorite = isFavorite
)
