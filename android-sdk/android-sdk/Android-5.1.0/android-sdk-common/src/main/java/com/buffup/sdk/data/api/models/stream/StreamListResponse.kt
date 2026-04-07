package com.buffup.sdk.data.api.models.stream

import com.google.gson.annotations.SerializedName

internal data class StreamListResponse(
    @SerializedName("pagination")
    val pagination: Pagination?,
    @SerializedName("streams")
    val streams: List<StreamResponse>?,
)
