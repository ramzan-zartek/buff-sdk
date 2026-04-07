package com.buffup.sdk.data.api.models.group

import java.io.Serializable

internal data class Group(
    val createdAt: Any?,
    val id: String,
    val channelId: String?,
    val inviteCode: String?,
    val name: String,
    val membersCount: Int,
    val ownerId: String,
    val isLocked: Boolean,
    val updatedAt: Any?,
    var isRemoved: Boolean = false,
    var isOwner: Boolean = false
) : Serializable {

    companion object {
        val empty = Group(
            createdAt = null,
            id = "",
            inviteCode = "",
            channelId = "",
            name = "",
            membersCount = 0,
            ownerId = "",
            isLocked = false,
            updatedAt = null
        )
    }
}
