package com.buffup.sdk.data.api.models.reactions

import com.google.gson.annotations.SerializedName

class ReactionDto(
    @SerializedName("time_offset_seconds")
    val delay: Float,
    @SerializedName("reaction_image_url")
    val imageUrl: String?,
    @SerializedName("size")
    val size: String,
    @SerializedName("speed")
    val speed: String
)