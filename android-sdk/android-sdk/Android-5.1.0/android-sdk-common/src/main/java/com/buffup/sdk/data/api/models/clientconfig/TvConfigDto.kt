package com.buffup.sdk.data.api.models.clientconfig

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

internal data class TvConfigDto(
    @SerializedName("qrCode")
    val qrCode: QrCodeWrapperDto
)

internal data class QrCodeWrapperDto(
    @SerializedName("url")
    val url: String,
    @SerializedName("text")
    val text: JsonObject
)
