package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

internal data class ExchangeTokenRequest(
    @SerializedName("refreshToken") val refreshToken: String,
)
