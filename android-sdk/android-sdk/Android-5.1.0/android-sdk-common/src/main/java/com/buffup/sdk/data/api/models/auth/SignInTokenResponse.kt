package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

internal data class SignInTokenResponse(
    @SerializedName("token") val token: String,
)
