package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.clientconfig.ClientConfigDto
import retrofit2.http.GET

internal interface ClientConfigService {

    @UserAuthHeader
    @GET("/full")
    suspend fun getClientConfig(): ClientConfigDto
}
