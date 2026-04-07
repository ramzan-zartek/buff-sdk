package com.buffup.sdk.data.api.models.leaderboard

import com.buffup.sdk.common.mediator.StringEnumValue
import com.google.gson.annotations.SerializedName

internal data class LeaderBoardStandingResponse(
    @SerializedName("standing") val leaderBoardStanding: LeaderBoardStanding,
)

internal data class LeaderBoardStanding(
    @SerializedName("leaderboardId") val leaderboardId: String,
    @SerializedName("entityId") val entityId: String,
    @SerializedName("method") val standingMethod: StandingMethod,
    @SerializedName("standing") val standing: Standing
)

internal data class Standing(
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("position") val position: Int? = null,
    @SerializedName("totalPoints") val totalPoints: Int? = null,
    @SerializedName("score") val score: Float? = null,
)

internal enum class StandingMethod {
    @StringEnumValue("NOT_PRESENT")
    NOT_PRESENT,

    @StringEnumValue("RANKED")
    RANKED,

    @StringEnumValue("PERCENTILE")
    PERCENTILE,

    @StringEnumValue("REQUIRES_PAYMENT")
    REQUIRES_PAYMENT
}
