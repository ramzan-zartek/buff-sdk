package com.buffup.sdk.data.api.models.assets

import com.google.gson.annotations.SerializedName

internal data class AvailableAvatarsResponse(
    @SerializedName("pagination")
    val pagination: Pagination,
    @SerializedName("assets")
    val assets: List<Asset>
)

internal data class Pagination(
    @SerializedName("next")
    val next: String
)

internal data class Asset(
    @SerializedName("id")
    val id: String,
    @SerializedName("publicURL")
    val publicUrl: String,
    @SerializedName("fileName")
    val fileName: String
)
