package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.config.StreamConfig
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

internal interface ConfigService {

    @UserAuthHeader
    @GET("stream-config/{streamId}")
    @Headers("Accept: version=2.0.0")
    suspend fun getStreamConfig(
        @Path("streamId") streamId: String
    ): StreamConfig
}
