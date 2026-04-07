package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class GroupLeaderboard(
    @SerializedName("standings") val standings: List<GroupLeaderboardStanding>
)
