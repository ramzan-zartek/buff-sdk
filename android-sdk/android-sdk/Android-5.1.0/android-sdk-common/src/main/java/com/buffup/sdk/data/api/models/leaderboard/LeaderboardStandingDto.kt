package com.buffup.sdk.data.api.models.leaderboard

import com.google.gson.annotations.SerializedName

internal data class LeaderboardStandingDto(
    @SerializedName("userId") val userId: String,
    @SerializedName("method") val method: StandingMethod,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("profilePicture") val profilePicture: String? = null,
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("position") val position: Int? = null,
    @SerializedName("points") val points: Int? = null,
    @SerializedName("percentile") val percentile: Float? = null
)