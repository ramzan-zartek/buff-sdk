package com.buffup.sdk.data.api.models.buff

import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal data class VodDataResponse(
    @SerializedName("id")
    val vodId: String,
    @SerializedName("streamId")
    val streamId: String,
    @SerializedName("createdAt")
    val createdAt: DateTime?,
    @SerializedName("updatedAt")
    val updatedAt: DateTime?,
)
