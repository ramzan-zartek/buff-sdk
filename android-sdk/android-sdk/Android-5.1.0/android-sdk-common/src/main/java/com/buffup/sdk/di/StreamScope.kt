package com.buffup.sdk.di

data class StreamScope(
    val gameId: String,
    val streamId: String,
    val scopeId: String = streamId,
)
