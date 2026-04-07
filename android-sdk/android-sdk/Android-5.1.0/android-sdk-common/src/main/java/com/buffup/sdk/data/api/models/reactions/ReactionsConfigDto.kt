package com.buffup.sdk.data.api.models.reactions

import com.google.gson.annotations.SerializedName

internal data class ReactionsConfigDto(
    @SerializedName("enabled")
    val enabled: Boolean?,
    @SerializedName("direction")
    val direction: String?,
    @SerializedName("availableReactions")
    val availableReactions: List<AvailableReaction>?
)

internal data class AvailableReaction(
    @SerializedName("id")
    val id: String,
    @SerializedName("imageUrl")
    val imageURL: String?
)