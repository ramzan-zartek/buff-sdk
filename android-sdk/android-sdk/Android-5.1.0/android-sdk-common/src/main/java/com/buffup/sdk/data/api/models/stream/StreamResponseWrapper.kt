package com.buffup.sdk.data.api.models.stream

import com.google.gson.annotations.SerializedName

internal data class StreamResponseWrapper(
    @SerializedName("stream")
    val stream: StreamResponse,
)
