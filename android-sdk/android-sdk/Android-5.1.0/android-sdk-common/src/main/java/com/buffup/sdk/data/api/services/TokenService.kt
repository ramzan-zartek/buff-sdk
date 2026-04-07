package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.models.auth.ExchangeTokenRequest
import com.buffup.sdk.data.api.models.auth.SignInTokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

internal interface TokenService {
    @POST("auth/token-exchange")
    fun exchangeRefreshToken(
        @Body request: ExchangeTokenRequest,
    ): Call<SignInTokenResponse>
}
