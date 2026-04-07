package com.buffup.sdk.common.extensions

import com.buffup.sdk.models.stream.Stream
import com.buffup.sdk.models.stream.StreamSummary

fun Stream.isVOD() = (endedAt != null && endedAt < System.currentTimeMillis())

fun StreamSummary.isVOD() = (endedAt != null && endedAt < System.currentTimeMillis())
