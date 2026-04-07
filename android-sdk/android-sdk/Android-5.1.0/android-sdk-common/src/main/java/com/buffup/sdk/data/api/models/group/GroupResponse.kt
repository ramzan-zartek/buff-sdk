package com.buffup.sdk.data.api.models.group

import java.io.Serializable

internal data class GroupResponse(
    val channelId: String?,
    val code: String,
    val createdAt: String,
    val id: String,
    val locked: Boolean,
    val members: List<Member>?,
    val name: String,
    val owner: String,
    val updatedAt: String
) : Serializable

internal fun GroupResponse.toDomainModel(userId: String? = null): Group {
    return Group(
        createdAt = createdAt,
        channelId = channelId,
        id = id,
        inviteCode = code,
        name = name,
        membersCount = members?.size ?: 0,
        ownerId = owner,
        updatedAt = updatedAt,
        isLocked = locked,
        isRemoved = members?.firstOrNull { it.userId == userId } == null
    )
}
