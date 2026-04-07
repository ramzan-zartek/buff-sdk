package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Labels(
    @SerializedName("label_global")
    val global: String,
    @SerializedName("label_now")
    val now: String,
    @SerializedName("label_ranking")
    val ranking: String
)
