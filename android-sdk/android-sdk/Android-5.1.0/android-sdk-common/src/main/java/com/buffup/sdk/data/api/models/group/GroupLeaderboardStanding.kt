package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class GroupLeaderboardStanding(
    @SerializedName("points") val points: Int,
    @SerializedName("position") val position: Int,
    @SerializedName("rank") val rank: Int,
    @SerializedName("user") val user: GroupLeaderboardUser
)
