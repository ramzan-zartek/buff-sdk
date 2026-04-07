package com.buffup.app.data

import retrofit2.http.GET

interface SettingsRestService {

    @GET("https://buffup-public.prod.buffup.net/video_file_list.json")
    suspend fun getVideList(): VideoListResponse

    @GET("https://buffup-web-sdk.core.buffup.net/buffup-web-sdk/accounts.json")
    suspend fun getClientList(): ClientListResponse
}