package com.buffup.sdk.models.leaderboard

import com.buffup.sdk.data.api.models.voteable.LocalisationTextWrapper
import com.buffup.sdk.models.buffs.SponsorWrapper
import com.google.gson.annotations.SerializedName

internal data class Leaderboard(
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("deletedAt") val deletedAt: String,
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("gameIds") val gameIds: List<String>,
    @SerializedName("restrictEntityIds") val restrictEntityIds: List<String>?,
    @SerializedName("sponsor") val sponsor: SponsorWrapper?,
    @SerializedName("title") val title: LocalisationTextWrapper?,
    @SerializedName("updatedAt") val updatedAt: String
) {

    var displayTitle: String? = null

    companion object {
        val empty = Leaderboard(
            createdAt = "",
            deletedAt = "",
            id = "",
            name = "",
            gameIds = listOf(),
            restrictEntityIds = listOf(),
            sponsor = null,
            updatedAt = "",
            title = LocalisationTextWrapper(emptyList())
        )
    }
}
