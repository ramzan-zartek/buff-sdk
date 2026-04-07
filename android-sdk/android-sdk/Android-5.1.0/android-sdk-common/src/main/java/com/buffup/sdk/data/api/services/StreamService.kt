package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.stream.StreamListResponse
import com.buffup.sdk.data.api.models.stream.StreamResponseWrapper
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface StreamService {

    @UserAuthHeader
    @GET("streams")
    suspend fun getStreams(@Query("page") page: Int?, @Query("pagination.pageSize") size: Int?): StreamListResponse

    @UserAuthHeader
    @GET("streams/{streamId}")
    suspend fun getStreamDetails(@Path("streamId") streamId: String): StreamResponseWrapper

    @UserAuthHeader
    @GET("streams")
    suspend fun getFilteredStreams(
        @Query("title") streamTitle: String?,
        @Query("filter") providerId: String?,
        @Query("page") page: Int?,
        @Query("size") size: Int?
    ): StreamListResponse
}
