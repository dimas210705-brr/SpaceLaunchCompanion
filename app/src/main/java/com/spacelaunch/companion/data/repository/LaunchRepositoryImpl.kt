package com.spacelaunch.companion.data.repository

import com.spacelaunch.companion.data.local.dao.FavoriteDao
import com.spacelaunch.companion.data.local.dao.LaunchDao
import com.spacelaunch.companion.data.local.entity.FavoriteEntity
import com.spacelaunch.companion.data.mapper.toAgencyEntity
import com.spacelaunch.companion.data.mapper.toDomain
import com.spacelaunch.companion.data.mapper.toLaunchEntity
import com.spacelaunch.companion.data.mapper.toPadEntity
import com.spacelaunch.companion.data.mapper.toRocketEntity
import com.spacelaunch.companion.data.remote.api.SpaceLaunchApi
import com.spacelaunch.companion.domain.model.Launch
import com.spacelaunch.companion.domain.model.Resource
import com.spacelaunch.companion.domain.repository.LaunchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LaunchRepositoryImpl @Inject constructor(
    private val api: SpaceLaunchApi,
    private val launchDao: LaunchDao,
    private val favoriteDao: FavoriteDao
) : LaunchRepository {

    private var currentOffset = 0
    private var hasMore = true

    override fun getUpcomingLaunches(search: String?): Flow<Resource<List<Launch>>> = flow {
        emit(Resource.Loading)

        currentOffset = 0
        hasMore = true

        try {
            val response = api.getUpcomingLaunches(
                limit = PAGE_SIZE,
                offset = 0,
                search = search
            )

            val launches = response.results
            val launchEntities = launches.map { it.toLaunchEntity() }
            val agencies = launches.mapNotNull { it.toAgencyEntity() }
            val rockets = launches.mapNotNull { it.toRocketEntity() }
            val pads = launches.mapNotNull { it.toPadEntity() }

            if (search == null) {
                launchDao.clearLaunches()
            }
            launchDao.insertLaunches(launchEntities)
            launchDao.insertAgencies(agencies)
            launchDao.insertRockets(rockets)
            launchDao.insertPads(pads)

            currentOffset = PAGE_SIZE
            hasMore = response.next != null

            emit(Resource.Success(launches.map { it.toDomain() }))
        } catch (e: Exception) {
            val cached = getCachedLaunches()
            if (cached.isNotEmpty()) {
                emit(Resource.Success(cached))
            } else {
                emit(Resource.Error(e.message ?: "Неизвестная ошибка", e))
            }
        }
    }

    override fun loadMoreLaunches(search: String?): Flow<Resource<List<Launch>>> = flow {
        if (!hasMore) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        emit(Resource.Loading)

        try {
            val response = api.getUpcomingLaunches(
                limit = PAGE_SIZE,
                offset = currentOffset,
                search = search
            )

            val launches = response.results
            val launchEntities = launches.map { it.toLaunchEntity() }
            val agencies = launches.mapNotNull { it.toAgencyEntity() }
            val rockets = launches.mapNotNull { it.toRocketEntity() }
            val pads = launches.mapNotNull { it.toPadEntity() }

            launchDao.insertLaunches(launchEntities)
            launchDao.insertAgencies(agencies)
            launchDao.insertRockets(rockets)
            launchDao.insertPads(pads)

            currentOffset += PAGE_SIZE
            hasMore = response.next != null

            emit(Resource.Success(launches.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Не удалось загрузить ещё", e))
        }
    }

    override suspend fun getLaunchDetails(id: String): Resource<Launch> {
        return try {
            val dto = api.getLaunchDetails(id)

            launchDao.insertLaunches(listOf(dto.toLaunchEntity()))
            dto.toAgencyEntity()?.let { launchDao.insertAgencies(listOf(it)) }
            dto.toRocketEntity()?.let { launchDao.insertRockets(listOf(it)) }
            dto.toPadEntity()?.let { launchDao.insertPads(listOf(it)) }

            val isFav = favoriteDao.isFavorite(id).first()
            Resource.Success(dto.toDomain(isFav))
        } catch (e: Exception) {
            val cached = getCachedLaunchById(id)
            if (cached != null) {
                Resource.Success(cached)
            } else {
                Resource.Error(e.message ?: "Не удалось загрузить детали запуска", e)
            }
        }
    }

    override suspend fun toggleFavorite(launchId: String) {
        val isFav = favoriteDao.isFavorite(launchId).first()
        if (isFav) {
            favoriteDao.removeFavorite(FavoriteEntity(launchId = launchId))
        } else {
            favoriteDao.addFavorite(FavoriteEntity(launchId = launchId))
        }
    }

    override fun getFavoriteLaunches(): Flow<List<Launch>> {
        return favoriteDao.getAllFavorites().map { favorites ->
            favorites.mapNotNull { fav ->
                val entity = launchDao.getLaunchById(fav.launchId)
                entity?.let { launch ->
                    val agency = launch.agencyId?.let { launchDao.getAgencyById(it) }
                    val rocket = launch.rocketConfigId?.let { launchDao.getRocketById(it) }
                    val pad = launch.padId?.let { launchDao.getPadById(it) }
                    launch.toDomain(agency, rocket, pad, isFavorite = true)
                }
            }
        }
    }

    override fun isFavorite(launchId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(launchId)
    }

    override fun getAvailableAgencies(): Flow<List<String>> {
        return launchDao.getDistinctAgencyNames()
    }

    override fun getAvailableCountries(): Flow<List<String>> {
        return launchDao.getDistinctCountryCodes()
    }

    private suspend fun getCachedLaunches(): List<Launch> {
        val entities = launchDao.getAllLaunches().first()
        return entities.map { entity ->
            val agency = entity.agencyId?.let { launchDao.getAgencyById(it) }
            val rocket = entity.rocketConfigId?.let { launchDao.getRocketById(it) }
            val pad = entity.padId?.let { launchDao.getPadById(it) }
            entity.toDomain(agency, rocket, pad)
        }
    }

    private suspend fun getCachedLaunchById(id: String): Launch? {
        val entity = launchDao.getLaunchById(id) ?: return null
        val agency = entity.agencyId?.let { launchDao.getAgencyById(it) }
        val rocket = entity.rocketConfigId?.let { launchDao.getRocketById(it) }
        val pad = entity.padId?.let { launchDao.getPadById(it) }
        return entity.toDomain(agency, rocket, pad)
    }

    companion object {
        private const val PAGE_SIZE = 15
    }
}
