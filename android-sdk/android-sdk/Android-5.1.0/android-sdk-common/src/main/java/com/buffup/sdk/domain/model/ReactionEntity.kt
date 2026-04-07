package com.buffup.sdk.domain.model

import androidx.compose.ui.graphics.ImageBitmap

data class ReactionEntity(
    val id: String,
    val delay: Int,
    val url: String,
    val bitmap: ImageBitmap?,
    val size: ReactionSize,
    val speed: ReactionSpeed,
    val startingPositionPercentage: Float,
    val isLocal: Boolean
)