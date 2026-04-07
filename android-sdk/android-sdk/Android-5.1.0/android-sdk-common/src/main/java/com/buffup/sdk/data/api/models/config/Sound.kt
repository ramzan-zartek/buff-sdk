package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Sound(
    @SerializedName("buffSoundURL")
    val buffSoundURL: String?,
    @SerializedName("defaultOn")
    val defaultOn: Boolean,
    @SerializedName("playSoundOnBuff")
    val playSoundOnBuff: Boolean
)
