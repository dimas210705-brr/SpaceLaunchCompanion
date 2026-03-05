package com.spacelaunch.companion.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spacelaunch.companion.data.local.dao.FavoriteDao
import com.spacelaunch.companion.data.local.dao.LaunchDao
import com.spacelaunch.companion.data.local.entity.AgencyEntity
import com.spacelaunch.companion.data.local.entity.FavoriteEntity
import com.spacelaunch.companion.data.local.entity.LaunchEntity
import com.spacelaunch.companion.data.local.entity.PadEntity
import com.spacelaunch.companion.data.local.entity.RocketEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db: SpaceLaunchDatabase
    private lateinit var launchDao: LaunchDao
    private lateinit var favoriteDao: FavoriteDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SpaceLaunchDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        launchDao = db.launchDao()
        favoriteDao = db.favoriteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndRetrieveLaunch() = runTest {
        val launch = LaunchEntity(
            id = "test-1",
            name = "Test Launch",
            statusName = "Go",
            statusAbbrev = "Go",
            net = "2024-01-01T00:00:00Z",
            windowStart = null,
            windowEnd = null,
            imageUrl = null,
            missionName = null,
            missionDescription = null,
            missionType = null,
            agencyId = null,
            rocketConfigId = null,
            padId = null
        )

        launchDao.insertLaunches(listOf(launch))
        val result = launchDao.getLaunchById("test-1")

        assertNotNull(result)
        assertEquals("Test Launch", result!!.name)
    }

    @Test
    fun insertAndRetrieveRelatedEntities() = runTest {
        val agency = AgencyEntity(1, "SpaceX", "Commercial", "USA")
        val rocket = RocketEntity(1, "Falcon 9", "Falcon", "Falcon 9 Block 5", "Block 5")
        val pad = PadEntity(1, "SLC-40", null, null, "Cape Canaveral", "USA")

        launchDao.insertAgencies(listOf(agency))
        launchDao.insertRockets(listOf(rocket))
        launchDao.insertPads(listOf(pad))

        assertEquals("SpaceX", launchDao.getAgencyById(1)?.name)
        assertEquals("Falcon 9", launchDao.getRocketById(1)?.name)
        assertEquals("SLC-40", launchDao.getPadById(1)?.name)
    }

    @Test
    fun addAndRemoveFavorite() = runTest {
        val favorite = FavoriteEntity(launchId = "launch-1")

        favoriteDao.addFavorite(favorite)
        assertTrue(favoriteDao.isFavorite("launch-1").first())

        favoriteDao.removeFavorite(favorite)
        assertFalse(favoriteDao.isFavorite("launch-1").first())
    }

    @Test
    fun getAllFavorites() = runTest {
        favoriteDao.addFavorite(FavoriteEntity("a"))
        favoriteDao.addFavorite(FavoriteEntity("b"))
        favoriteDao.addFavorite(FavoriteEntity("c"))

        val favorites = favoriteDao.getAllFavorites().first()
        assertEquals(3, favorites.size)
    }

    @Test
    fun getDistinctAgencyNames() = runTest {
        launchDao.insertAgencies(
            listOf(
                AgencyEntity(1, "SpaceX", "Commercial", "USA"),
                AgencyEntity(2, "NASA", "Government", "USA"),
                AgencyEntity(3, "ESA", "Government", "EU")
            )
        )

        val names = launchDao.getDistinctAgencyNames().first()
        assertEquals(3, names.size)
        assertTrue(names.contains("SpaceX"))
        assertTrue(names.contains("NASA"))
    }

    @Test
    fun getDistinctCountryCodes() = runTest {
        launchDao.insertPads(
            listOf(
                PadEntity(1, "SLC-40", null, null, "Cape Canaveral", "USA"),
                PadEntity(2, "Baikonur", null, null, "Kazakhstan", "KAZ"),
                PadEntity(3, "LC-39A", null, null, "Cape Canaveral", "USA")
            )
        )

        val codes = launchDao.getDistinctCountryCodes().first()
        assertEquals(2, codes.size)
        assertTrue(codes.contains("USA"))
        assertTrue(codes.contains("KAZ"))
    }

    @Test
    fun clearLaunches() = runTest {
        launchDao.insertLaunches(
            listOf(
                LaunchEntity("1", "L1", null, null, null, null, null, null, null, null, null, null, null, null),
                LaunchEntity("2", "L2", null, null, null, null, null, null, null, null, null, null, null, null)
            )
        )

        launchDao.clearLaunches()
        val all = launchDao.getAllLaunches().first()
        assertTrue(all.isEmpty())
    }
}
