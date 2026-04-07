package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

internal data class SignInResponse(

    @SerializedName("token") val token: String,
    @SerializedName("id") val id: Long

)
