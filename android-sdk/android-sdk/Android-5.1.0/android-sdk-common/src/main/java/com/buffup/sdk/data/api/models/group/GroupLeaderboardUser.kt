package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class GroupLeaderboardUser(
    @SerializedName("displayName") val displayName: String,
    @SerializedName("id") val id: String,
    @SerializedName("profilePicture") val profilePicture: String
)
