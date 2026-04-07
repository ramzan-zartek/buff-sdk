package com.buffup.sdk.data.api.models.screen

import com.google.gson.annotations.SerializedName

data class CreateScreenRequest(
    @SerializedName("streamID")
    val streamId: String,
    @SerializedName("secret")
    val deviceId: String
)
