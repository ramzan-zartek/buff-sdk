package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.SkipRefreshToken
import com.buffup.sdk.data.api.models.auth.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthService {

    @SkipRefreshToken
    @POST("auth/otp/email")
    suspend fun signInUsingEmail(
        @Body request: SignInEmailRequest,
    ): Response<Unit>

    @SkipRefreshToken
    @POST("auth/login")
    suspend fun verifyEmailOTP(
        @Body request: VerifyEmailOTPRequest,
    ): VerifyEmailOTPResponse

    @SkipRefreshToken
    @POST("/users/me")
    suspend fun signInAnonymously(
        @Body request: SignInAnonymouslyRequest
    ): SignInAnonymouslyResponse
}
