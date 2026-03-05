package com.spacelaunch.companion.data.remote.api

import com.spacelaunch.companion.data.remote.dto.LaunchDto
import com.spacelaunch.companion.data.remote.dto.LaunchListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpaceLaunchApi {

    @GET("launch/upcoming/")
    suspend fun getUpcomingLaunches(
        @Query("limit") limit: Int = 15,
        @Query("offset") offset: Int = 0,
        @Query("search") search: String? = null
    ): LaunchListResponse

    @GET("launch/{id}/")
    suspend fun getLaunchDetails(
        @Path("id") id: String
    ): LaunchDto

    companion object {
        const val BASE_URL = "https://ll.thespacedevs.com/2.0.0/"
    }
}
