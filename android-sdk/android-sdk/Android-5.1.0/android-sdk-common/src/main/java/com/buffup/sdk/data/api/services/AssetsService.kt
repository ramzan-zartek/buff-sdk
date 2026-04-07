package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.assets.AvailableAvatarsResponse
import retrofit2.http.GET
import retrofit2.http.Query

internal interface AssetsService {

    @GET("/assets/profile-pictures")
    @UserAuthHeader
    suspend fun getAvailableAvatars(
        @Query("pagination.pageSize") size: Int = DEFAULT_SIZE,
        @Query("pagination.pageToken") token: String? = null
    ): AvailableAvatarsResponse

    companion object {

        private const val DEFAULT_SIZE = 1000
    }
}
