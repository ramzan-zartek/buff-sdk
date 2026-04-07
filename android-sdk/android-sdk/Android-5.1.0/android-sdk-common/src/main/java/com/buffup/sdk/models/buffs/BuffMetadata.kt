package com.buffup.sdk.models.buffs

internal data class BuffMetadata(
    val gameId: String,
    val buffId: String,
    val buffStatus: BuffStatus,
    val buffType: BuffType,
    val priority: Int,
    val isVod: Boolean,
    val isWelcomeBuff: Boolean = false
)
