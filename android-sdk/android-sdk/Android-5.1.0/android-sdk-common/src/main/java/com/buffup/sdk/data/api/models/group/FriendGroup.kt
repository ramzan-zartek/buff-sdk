package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class FriendGroup(
    @SerializedName("id") val id: String,
    @SerializedName("leaderboard") val groupLeaderboard: GroupLeaderboard,
    @SerializedName("name") val name: String
)
