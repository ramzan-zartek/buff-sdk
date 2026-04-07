package com.buffup.sdk.models.chat

internal data class SenderData(
    val name: String,
    val id: String?,
    val eTag: String = "",
    val updated: String = "",
    val profileUrl: String = ""
)
