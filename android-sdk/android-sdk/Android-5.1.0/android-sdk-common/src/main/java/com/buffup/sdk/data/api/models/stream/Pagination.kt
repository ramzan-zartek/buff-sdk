package com.buffup.sdk.data.api.models.stream

import com.google.gson.annotations.SerializedName

internal data class Pagination(
    @SerializedName("nextPageToken")
    val nextPageToken: String,
)
