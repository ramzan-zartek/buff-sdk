package com.buffup.sdk.models.chat

internal data class MessageContent(
    val id: String?,
    val text: String,
    val type: String?,
    val sender: SenderData?,
    val createdAt: String?
)
