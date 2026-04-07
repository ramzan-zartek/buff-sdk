package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.models.translations.StringResources
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

internal interface StringsService {

    @GET("buffup-web-sdk/translations/Android/values-{languageCode}/strings.xml")
    suspend fun getStringResource(@Path("languageCode") languageCode: String): Response<StringResources>

}