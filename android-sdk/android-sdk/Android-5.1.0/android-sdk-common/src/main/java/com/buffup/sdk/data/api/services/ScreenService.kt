package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.models.screen.CreateScreenRequest
import com.buffup.sdk.data.api.models.screen.ScreenDataResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface ScreenService {

    @POST("screens")
    suspend fun registerScreen(@Body createScreenRequest: CreateScreenRequest): ScreenDataResponse

    @GET("screens/secret/{secret}")
    suspend fun getScreen(@Path("secret") deviceId: String): ScreenDataResponse

    @GET("screens/{id}")
    suspend fun getScreenDataFromScreenId(@Path("id") screenId: String): ScreenDataResponse
}
