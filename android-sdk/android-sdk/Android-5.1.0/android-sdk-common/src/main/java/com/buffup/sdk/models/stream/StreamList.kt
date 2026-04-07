package com.buffup.sdk.models.stream

import com.buffup.sdk.models.Metadata

data class StreamList(
    val data: List<Stream>,
    val metadata: Metadata?
)

data class StreamSummaryList(
    val data: List<StreamSummary>,
    val metadata: Metadata?
)
