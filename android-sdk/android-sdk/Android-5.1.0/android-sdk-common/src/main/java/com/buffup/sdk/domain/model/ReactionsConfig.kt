package com.buffup.sdk.domain.model

internal data class ReactionsConfig(
    val enabled: Boolean,
    val directionConfig: DirectionConfig,
    val reactions: List<Reaction>
)

internal data class Reaction(
    val id: String,
    val imageUrl: String?
)

internal enum class DirectionConfig {
    VERTICAL, HORIZONTAL
}