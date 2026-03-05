package com.spacelaunch.companion.domain

import com.spacelaunch.companion.data.local.entity.AgencyEntity
import com.spacelaunch.companion.data.local.entity.LaunchEntity
import com.spacelaunch.companion.data.local.entity.PadEntity
import com.spacelaunch.companion.data.local.entity.RocketEntity
import com.spacelaunch.companion.data.mapper.toDomain
import com.spacelaunch.companion.data.remote.dto.AgencyDto
import com.spacelaunch.companion.data.remote.dto.LaunchDto
import com.spacelaunch.companion.data.remote.dto.LocationDto
import com.spacelaunch.companion.data.remote.dto.MissionDto
import com.spacelaunch.companion.data.remote.dto.PadDto
import com.spacelaunch.companion.data.remote.dto.RocketConfigDto
import com.spacelaunch.companion.data.remote.dto.RocketDto
import com.spacelaunch.companion.data.remote.dto.StatusDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun `LaunchDto toDomain maps all fields correctly`() {
        val dto = LaunchDto(
            id = "abc-123",
            name = "Test Launch",
            status = StatusDto(1, "Go for Launch", "Go"),
            net = "2024-06-01T12:00:00Z",
            windowStart = "2024-06-01T12:00:00Z",
            windowEnd = "2024-06-01T16:00:00Z",
            image = "https://img.example.com/rocket.jpg",
            launchServiceProvider = AgencyDto(1, "NASA", "Government", "USA"),
            rocket = RocketDto(1, RocketConfigDto(1, "SLS", "SLS", "Space Launch System", "Block 1")),
            mission = MissionDto(1, "Artemis", "Moon mission", "Exploration"),
            pad = PadDto(1, "LC-39B", null, null, LocationDto(1, "Kennedy Space Center", "USA"))
        )

        val domain = dto.toDomain(isFavorite = true)

        assertEquals("abc-123", domain.id)
        assertEquals("Test Launch", domain.name)
        assertEquals("Go for Launch", domain.statusName)
        assertEquals("Go", domain.statusAbbrev)
        assertEquals("NASA", domain.agency?.name)
        assertEquals("USA", domain.agency?.countryCode)
        assertEquals("Space Launch System", domain.rocket?.fullName)
        assertEquals("Artemis", domain.mission?.name)
        assertEquals("Kennedy Space Center", domain.pad?.locationName)
        assertTrue(domain.isFavorite)
    }

    @Test
    fun `LaunchDto toDomain handles null nested objects`() {
        val dto = LaunchDto(
            id = "xyz",
            name = "Minimal Launch",
            status = null,
            net = null,
            windowStart = null,
            windowEnd = null,
            image = null,
            launchServiceProvider = null,
            rocket = null,
            mission = null,
            pad = null
        )

        val domain = dto.toDomain()

        assertEquals("xyz", domain.id)
        assertEquals("Unknown", domain.statusName)
        assertNull(domain.agency)
        assertNull(domain.rocket)
        assertNull(domain.mission)
        assertNull(domain.pad)
        assertNull(domain.imageUrl)
    }

    @Test
    fun `LaunchEntity toDomain maps with related entities`() {
        val launchEntity = LaunchEntity(
            id = "entity-1",
            name = "Entity Launch",
            statusName = "TBD",
            statusAbbrev = "TBD",
            net = "2024-07-01T00:00:00Z",
            windowStart = null,
            windowEnd = null,
            imageUrl = null,
            missionName = "Test Mission",
            missionDescription = "A test",
            missionType = "Test",
            agencyId = 1,
            rocketConfigId = 2,
            padId = 3
        )

        val agency = AgencyEntity(1, "ESA", "Government", "EU")
        val rocket = RocketEntity(2, "Ariane 6", "Ariane", "Ariane 64", "64")
        val pad = PadEntity(3, "ELA-4", null, null, "Kourou", "GUF")

        val domain = launchEntity.toDomain(agency, rocket, pad, isFavorite = false)

        assertEquals("entity-1", domain.id)
        assertEquals("ESA", domain.agency?.name)
        assertEquals("Ariane 64", domain.rocket?.fullName)
        assertEquals("Kourou", domain.pad?.locationName)
        assertNotNull(domain.mission)
        assertEquals("Test Mission", domain.mission?.name)
    }
}
