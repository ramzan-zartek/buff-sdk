package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

internal data class SignInAnonymouslyRequest(
    @SerializedName("opaqueID") val opaqueID: String
)
