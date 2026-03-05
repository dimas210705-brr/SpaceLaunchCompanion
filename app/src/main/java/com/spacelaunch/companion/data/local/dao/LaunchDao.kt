package com.spacelaunch.companion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spacelaunch.companion.data.local.entity.AgencyEntity
import com.spacelaunch.companion.data.local.entity.LaunchEntity
import com.spacelaunch.companion.data.local.entity.PadEntity
import com.spacelaunch.companion.data.local.entity.RocketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LaunchDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLaunches(launches: List<LaunchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgencies(agencies: List<AgencyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRockets(rockets: List<RocketEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPads(pads: List<PadEntity>)

    @Query("SELECT * FROM launches ORDER BY net ASC")
    fun getAllLaunches(): Flow<List<LaunchEntity>>

    @Query("SELECT * FROM launches WHERE id = :id")
    suspend fun getLaunchById(id: String): LaunchEntity?

    @Query("SELECT * FROM agencies WHERE id = :id")
    suspend fun getAgencyById(id: Int): AgencyEntity?

    @Query("SELECT * FROM rockets WHERE id = :id")
    suspend fun getRocketById(id: Int): RocketEntity?

    @Query("SELECT * FROM pads WHERE id = :id")
    suspend fun getPadById(id: Int): PadEntity?

    @Query("SELECT DISTINCT name FROM agencies WHERE name IS NOT NULL ORDER BY name")
    fun getDistinctAgencyNames(): Flow<List<String>>

    @Query(
        "SELECT DISTINCT locationCountryCode FROM pads " +
        "WHERE locationCountryCode IS NOT NULL ORDER BY locationCountryCode"
    )
    fun getDistinctCountryCodes(): Flow<List<String>>

    @Query("DELETE FROM launches")
    suspend fun clearLaunches()
}
