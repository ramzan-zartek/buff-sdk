package com.buffup.sdk.domain.model.globalchat

internal data class ChatMessage(
    val id: String,
    val text: String,
    val author: ChatMessageAuthor?,
    val dateTime: Long?,
    val timeToken: Long?,
    val canBeDeleted: Boolean
)

internal data class ChatMessageAuthor(
    val id: String?,
    val name: String,
    val profileImageUrl: String?
)