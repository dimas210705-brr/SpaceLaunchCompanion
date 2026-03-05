package com.spacelaunch.companion.data.repository

import app.cash.turbine.test
import com.spacelaunch.companion.data.local.dao.FavoriteDao
import com.spacelaunch.companion.data.local.dao.LaunchDao
import com.spacelaunch.companion.data.local.entity.FavoriteEntity
import com.spacelaunch.companion.data.remote.api.SpaceLaunchApi
import com.spacelaunch.companion.data.remote.dto.AgencyDto
import com.spacelaunch.companion.data.remote.dto.LaunchDto
import com.spacelaunch.companion.data.remote.dto.LocationDto
import com.spacelaunch.companion.data.remote.dto.MissionDto
import com.spacelaunch.companion.data.remote.dto.PadDto
import com.spacelaunch.companion.data.remote.dto.LaunchListResponse
import com.spacelaunch.companion.data.remote.dto.RocketConfigDto
import com.spacelaunch.companion.data.remote.dto.RocketDto
import com.spacelaunch.companion.data.remote.dto.StatusDto
import com.spacelaunch.companion.domain.model.Resource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LaunchRepositoryImplTest {

    private lateinit var api: SpaceLaunchApi
    private lateinit var launchDao: LaunchDao
    private lateinit var favoriteDao: FavoriteDao
    private lateinit var repository: LaunchRepositoryImpl

    private val testLaunchDto = LaunchDto(
        id = "test-id-123",
        name = "Falcon 9 | Starlink Group 6-30",
        status = StatusDto(id = 1, name = "Go for Launch", abbrev = "Go"),
        net = "2024-03-15T10:00:00Z",
        windowStart = "2024-03-15T10:00:00Z",
        windowEnd = "2024-03-15T14:00:00Z",
        image = "https://example.com/image.jpg",
        launchServiceProvider = AgencyDto(
            id = 121,
            name = "SpaceX",
            type = "Commercial",
            countryCode = "USA"
        ),
        rocket = RocketDto(
            id = 1,
            configuration = RocketConfigDto(
                id = 164,
                name = "Falcon 9",
                family = "Falcon",
                fullName = "Falcon 9 Block 5",
                variant = "Block 5"
            )
        ),
        mission = MissionDto(
            id = 100,
            name = "Starlink Group 6-30",
            description = "Batch of Starlink satellites",
            type = "Communications"
        ),
        pad = PadDto(
            id = 80,
            name = "SLC-40",
            wikiUrl = null,
            mapUrl = null,
            location = LocationDto(
                id = 12,
                name = "Cape Canaveral, FL, USA",
                countryCode = "USA"
            )
        )
    )

    @Before
    fun setup() {
        api = mockk()
        launchDao = mockk(relaxed = true)
        favoriteDao = mockk(relaxed = true)
        repository = LaunchRepositoryImpl(api, launchDao, favoriteDao)
    }

    @Test
    fun `getUpcomingLaunches returns Success when API succeeds`() = runTest {
        val response = LaunchListResponse(
            count = 1,
            next = null,
            previous = null,
            results = listOf(testLaunchDto)
        )
        coEvery { api.getUpcomingLaunches(any(), any(), any()) } returns response

        repository.getUpcomingLaunches().test {
            val loading = awaitItem()
            assertTrue(loading is Resource.Loading)

            val success = awaitItem()
            assertTrue(success is Resource.Success)
            val launches = (success as Resource.Success).data
            assertEquals(1, launches.size)
            assertEquals("test-id-123", launches[0].id)
            assertEquals("Falcon 9 | Starlink Group 6-30", launches[0].name)
            assertEquals("SpaceX", launches[0].agency?.name)

            awaitComplete()
        }

        coVerify { launchDao.clearLaunches() }
        coVerify { launchDao.insertLaunches(any()) }
    }

    @Test
    fun `getUpcomingLaunches returns cached data on API failure`() = runTest {
        coEvery { api.getUpcomingLaunches(any(), any(), any()) } throws RuntimeException("No network")
        every { launchDao.getAllLaunches() } returns flowOf(emptyList())

        repository.getUpcomingLaunches().test {
            val loading = awaitItem()
            assertTrue(loading is Resource.Loading)

            val result = awaitItem()
            assertTrue(result is Resource.Error)
            assertEquals("No network", (result as Resource.Error).message)

            awaitComplete()
        }
    }

    @Test
    fun `toggleFavorite adds when not favorited`() = runTest {
        every { favoriteDao.isFavorite("test-id") } returns flowOf(false)

        repository.toggleFavorite("test-id")

        coVerify { favoriteDao.addFavorite(match { it.launchId == "test-id" }) }
    }

    @Test
    fun `toggleFavorite removes when already favorited`() = runTest {
        every { favoriteDao.isFavorite("test-id") } returns flowOf(true)

        repository.toggleFavorite("test-id")

        coVerify { favoriteDao.removeFavorite(match { it.launchId == "test-id" }) }
    }

    @Test
    fun `getLaunchDetails returns Success when API succeeds`() = runTest {
        coEvery { api.getLaunchDetails("test-id-123") } returns testLaunchDto
        every { favoriteDao.isFavorite("test-id-123") } returns flowOf(false)

        val result = repository.getLaunchDetails("test-id-123")

        assertTrue(result is Resource.Success)
        val launch = (result as Resource.Success).data
        assertEquals("test-id-123", launch.id)
        assertEquals("Falcon 9 Block 5", launch.rocket?.fullName)
        assertEquals("SLC-40", launch.pad?.name)
    }
}
