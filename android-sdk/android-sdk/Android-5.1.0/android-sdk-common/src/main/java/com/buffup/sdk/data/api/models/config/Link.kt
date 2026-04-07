package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Link(
    @SerializedName("type")
    val type: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("url")
    val url: String
)
