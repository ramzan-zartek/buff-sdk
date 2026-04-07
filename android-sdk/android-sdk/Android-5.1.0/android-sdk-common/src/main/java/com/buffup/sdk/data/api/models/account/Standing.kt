package com.buffup.sdk.data.api.models.account

import com.google.gson.annotations.SerializedName

internal data class Standing(
    @SerializedName("leaderboardId") val leaderboardId: String = "",
    @SerializedName("entityId") val entityId: String = "",
    @SerializedName("totalPoints") val totalPoints: Int = 0,
    @SerializedName("rank") val rank: Int = 0,
    @SerializedName("position") val position: Int = 0,
)
