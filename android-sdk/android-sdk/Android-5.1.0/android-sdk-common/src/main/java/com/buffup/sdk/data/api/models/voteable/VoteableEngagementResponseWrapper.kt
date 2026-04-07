package com.buffup.sdk.data.api.models.voteable

import com.google.gson.annotations.SerializedName

internal data class VoteableEngagementResponseWrapper(
    @SerializedName("engagement") val engagement: VoteableEngagementResponse,
)

internal data class VoteableEngagementResponse(
    @SerializedName("voteableId") val voteableID: String,
    @SerializedName("gameId") val gameID: String,
    @SerializedName("views") val views: Int,
    @SerializedName("votesCast") val votesCast: Int,
    @SerializedName("votesCounted") val votesCounted: Int,
    @SerializedName("perAnswer") val perAnswer: List<VoteableEngagementPerAnswer>,
)

internal data class VoteableEngagementPerAnswer(
    @SerializedName("answerId") val answerID: String,
    @SerializedName("votesCast") val votesCast: Int,
    @SerializedName("votesCounted") val votesCounted: Int,
)
