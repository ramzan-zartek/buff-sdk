package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

/**
 * @response SingInResponse
 */
internal data class SignInTokenRequest(

    @SerializedName("key") val sdkKey: String,
    @SerializedName("secret") val sdkSecret: String

)
