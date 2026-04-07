package com.buffup.sdk.domain.model.globalchat

data class ChatConfig(
    val enabled: Boolean,
    val visible: Boolean,
    val isInitial: Boolean,
    val slowModeValue: Int,
    val pinnedMessageIsExpanded: Boolean
)