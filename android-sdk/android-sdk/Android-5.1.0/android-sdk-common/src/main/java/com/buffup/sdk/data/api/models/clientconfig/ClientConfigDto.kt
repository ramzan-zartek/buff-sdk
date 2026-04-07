package com.buffup.sdk.data.api.models.clientconfig

import com.google.gson.annotations.SerializedName

internal data class ClientConfigDto(
    @SerializedName("tv")
    val tvConfig: TvConfigDto?,
    @SerializedName("sdk")
    val sdkConfig: SdkConfigDto?,
    @SerializedName("signup")
    val signUpConfig: SignUpConfigDto?
)