package com.buffup.sdk.data.api.models.voteable

import com.google.gson.annotations.SerializedName

internal data class VoteResponseWrapper(
    @SerializedName("vote") val vote: VoteResponse,
)

internal data class VotesResponseWrapper(
    @SerializedName("votes") val votes: List<VoteResponse>,
)

internal data class VoteResponse(
    @SerializedName("gameId") val gameID: String,
    @SerializedName("voteableId") val voteableID: String,
    @SerializedName("answerId") val answerID: String,
    @SerializedName("voterId") val voterID: String,
    @SerializedName("state") val state: VoteState,
    @SerializedName("participationPoints") val bonusPoints: Int?
)
