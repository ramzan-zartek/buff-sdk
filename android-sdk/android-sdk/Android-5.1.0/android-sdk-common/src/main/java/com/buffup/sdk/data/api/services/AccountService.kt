package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.SkipRefreshToken
import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.account.StandingUserAccount
import com.buffup.sdk.data.api.models.account.UpdateDisplayNameRequest
import com.buffup.sdk.data.api.models.account.UpdateProfileAvatarRequest
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.data.api.models.auth.VerifyEmailOTPRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

internal interface AccountService {

    @UserAuthHeader
    @PATCH("users/{id}")
    suspend fun updateDisplayName(
        @Path("id") id: String,
        @Body requestBody: UpdateDisplayNameRequest,
    ): AuthUserAccount

    @SkipRefreshToken
    @PUT("users/{id}/email")
    suspend fun updateEmail(
        @Path("id") id: String,
        @Body requestBody: VerifyEmailOTPRequest,
    ): Response<Unit>

    @UserAuthHeader
    @PATCH("users/{id}")
    suspend fun updateProfileAvatar(
        @Path("id") id: String,
        @Body requestBody: UpdateProfileAvatarRequest,
    ): AuthUserAccount

    @UserAuthHeader
    @Multipart
    @PUT("users/profile/photo")
    suspend fun updatePhoto(
        @Part image: MultipartBody.Part,
    ): AuthUserAccount

    @UserAuthHeader
    @GET("users/me")
    suspend fun getUserProfilePrivate(): AuthUserAccount

    @UserAuthHeader
    @GET("users")
    suspend fun getUsers(@Query("ids", encoded = true) ids: String): List<StandingUserAccount>
}
