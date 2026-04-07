package com.buffup.sdk.data.api.models.voteable

import com.google.gson.annotations.SerializedName

internal data class CastVoteRequest(
    @SerializedName("answerId") val answerId: String,
    @SerializedName("voterId") val voterId: String,
    @SerializedName("viewedAt") val viewedAt: String
)
