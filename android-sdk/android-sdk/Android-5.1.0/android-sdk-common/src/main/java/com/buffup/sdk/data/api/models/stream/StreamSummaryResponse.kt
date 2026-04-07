package com.buffup.sdk.data.api.models.stream

import com.google.gson.annotations.SerializedName

internal data class StreamSummaryResponse(
    @SerializedName("favorite_sport")
    val favoriteSport: String?,
    @SerializedName("favorite_team")
    val favoriteTeam: String,
    @SerializedName("first_name")
    val firstName: String,
    @SerializedName("last_name")
    val lastName: String,
    @SerializedName("photo")
    val photo: String,
    @SerializedName("points")
    val points: Int,
    @SerializedName("rank")
    val rank: Int,
    @SerializedName("total_buffs")
    val totalBuffs: Int,
    @SerializedName("total_buffs_correct")
    val totalBuffsCorrect: Int,
    @SerializedName("total_buffs_played")
    val totalBuffsPlayed: Int,
    @SerializedName("total_buffs_resolvable")
    val totalBuffsResolvable: Int,
    @SerializedName("username")
    val username: String
)
