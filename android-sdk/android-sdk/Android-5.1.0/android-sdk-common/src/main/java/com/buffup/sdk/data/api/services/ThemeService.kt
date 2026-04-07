package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.models.theme.ThemeWrapperDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url

internal interface ThemeService {

    @GET("/buffup-web-sdk/{clientName}/themes_v2.5.json")
    suspend fun getThemes(@Path("clientName") clientName: String): Response<List<ThemeWrapperDto>>

    @GET
    @Streaming
    suspend fun downloadFont(@Url fontUrl: String): Response<ResponseBody>
}
