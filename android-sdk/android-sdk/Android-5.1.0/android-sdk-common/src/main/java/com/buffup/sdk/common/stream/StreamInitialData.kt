package com.buffup.sdk.common.stream

import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.themes.ThemeData

internal class StreamInitialData(
    val streamSummary: StreamSummary,
    val isVod: Boolean,
    val startTimeStamp: Long?,
    val theme: ThemeData,
    val uiVisible: Boolean
)