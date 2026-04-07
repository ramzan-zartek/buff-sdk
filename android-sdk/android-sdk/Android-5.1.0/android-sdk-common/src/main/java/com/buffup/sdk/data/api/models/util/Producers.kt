package com.buffup.sdk.data.api.models.util

import com.buffup.sdk.data.api.models.config.Config
import com.buffup.sdk.data.api.models.config.Link
import com.buffup.sdk.data.api.models.config.Sound

internal fun Config.resolveLinks(): List<Link> = emptyList()

internal fun Config.resolveSound(): Sound = Sound(
    buffSoundURL = votableSound,
    defaultOn = playVotableSound,
    playSoundOnBuff = playVotableSound,
)
