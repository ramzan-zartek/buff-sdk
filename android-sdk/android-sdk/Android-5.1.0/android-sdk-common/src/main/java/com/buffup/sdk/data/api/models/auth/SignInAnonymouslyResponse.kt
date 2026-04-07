package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal data class SignInAnonymouslyResponse(
    @SerializedName("refreshToken") val token: String,
    @SerializedName("userID") val userID: String,
    @SerializedName("expiresAt") val expiresAt: DateTime,
    @SerializedName("createdAt") val createdAt: DateTime,
)
