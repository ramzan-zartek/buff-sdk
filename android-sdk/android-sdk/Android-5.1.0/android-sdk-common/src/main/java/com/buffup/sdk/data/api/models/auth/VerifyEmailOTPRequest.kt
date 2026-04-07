package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

internal data class VerifyEmailOTPRequest(
    @SerializedName("email") val email: String,
    @SerializedName("otp") val oneTimePassword: String,
)
