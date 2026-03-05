package com.spacelaunch.companion.domain.repository

import com.spacelaunch.companion.domain.model.Launch
import com.spacelaunch.companion.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface LaunchRepository {

    fun getUpcomingLaunches(search: String? = null): Flow<Resource<List<Launch>>>

    fun loadMoreLaunches(search: String? = null): Flow<Resource<List<Launch>>>

    suspend fun getLaunchDetails(id: String): Resource<Launch>

    suspend fun toggleFavorite(launchId: String)

    fun getFavoriteLaunches(): Flow<List<Launch>>

    fun isFavorite(launchId: String): Flow<Boolean>

    fun getAvailableAgencies(): Flow<List<String>>

    fun getAvailableCountries(): Flow<List<String>>
}
