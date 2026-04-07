package com.buffup.sdk.ui.config.onboarding

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.config.OnboardRequest
import com.buffup.sdk.data.api.models.config.OnboardResponse
import com.buffup.sdk.data.api.models.config.WelcomeBuffResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface OnboardingService {
    @UserAuthHeader
    @GET("onboarding/welcome-buff/{buffId}")
    suspend fun getWelcomeBuff(@Path("buffId") buffId: String): WelcomeBuffResponse

    @UserAuthHeader
    @GET("onboarding/stream/{streamId}/onboarded/{userId}")
    suspend fun checkifUserOnboarded(@Path("streamId") streamId: String, @Path("userId") userId: String): Response<Unit>

    @UserAuthHeader
    @POST("onboarding/onboard-user")
    suspend fun onboardUser(@Body onboardBody: OnboardRequest): OnboardResponse
}
