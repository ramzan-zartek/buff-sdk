package com.buffup.sdk.data.api.models.reactions

import com.buffup.sdk.domain.model.DirectionConfig
import com.buffup.sdk.domain.model.Reaction
import com.buffup.sdk.domain.model.ReactionsConfig

internal fun ReactionsConfigDto.toDomainModel(): ReactionsConfig {
    val enabledAndNotEmpty = enabled == true && availableReactions.isNullOrEmpty().not()
    return ReactionsConfig(
        enabled = enabledAndNotEmpty,
        directionConfig = if (this.direction == "HORIZONTAL") DirectionConfig.HORIZONTAL else DirectionConfig.VERTICAL,
        reactions = availableReactions?.map { it.toDomainModel() } ?: emptyList()
    )
}

internal fun AvailableReaction.toDomainModel(): Reaction {
    return Reaction(id, imageURL)
}