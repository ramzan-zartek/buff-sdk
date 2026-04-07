package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Config(
    @SerializedName("hideMenu") val hideMenu: Boolean,
    @SerializedName("hideProfilePicture") val hideProfilePicture: Boolean,
    @SerializedName("allowProfileEdit") val allowProfileEdit: Boolean,
    @SerializedName("resolveVotableAfter") val resolveVotableAfter: Int,
    @SerializedName("playVoteableSound") val playVotableSound: Boolean,
    @SerializedName("voteableSound") val votableSound: String?,
    @SerializedName("theme") val theme: String?,
    @SerializedName("timeSync") val timeSync: Boolean,
    @SerializedName("secondScreenAppDelay") val secondScreenAppDelay: Int?,
    @SerializedName("welcomeBuffId") val welcomeBuffId: String? = null,
    @SerializedName("allowGamePoints") val allowGamePoints: Boolean? = null,
    @SerializedName("useLiveVoting") val useLiveVoting: Boolean? = null,
    @SerializedName("renderSportBuffUI") val renderSportBuffUI: Boolean? = null
)
