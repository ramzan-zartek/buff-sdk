package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class GroupUser(
    @SerializedName("friendGroups") val friendGroups: List<FriendGroup>,
    @SerializedName("id") val id: String
)
