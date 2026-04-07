package com.buffup.sdk.data.api.models.screen

import com.buffup.sdk.models.screen.ScreenData
import com.google.gson.annotations.SerializedName

internal data class ScreenDataResponse(
    @SerializedName("screenID")
    val screenId: String,
    @SerializedName("streamID")
    val streamId: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt")
    val updatedAt: String
)

internal fun ScreenDataResponse.toDomainModel(): ScreenData {
    return ScreenData(screenId, streamId)
}
