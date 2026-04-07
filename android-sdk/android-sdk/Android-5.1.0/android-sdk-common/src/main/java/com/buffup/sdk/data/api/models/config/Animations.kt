package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Animations(
    @SerializedName("buffAnimationIn")
    val buffAnimationIn: String,
    @SerializedName("buffAnimationOut")
    val buffAnimationOut: String,
    @SerializedName("autoHideMenu")
    val autoHideMenu: Boolean
)
