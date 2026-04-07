package com.buffup.sdk.models.buffs

import com.buffup.sdk.data.api.models.voteable.VoteResponse
import com.buffup.sdk.models.common.Language

internal data class BuffVod(
    val votableId: String,
    val time: Long,
    val status: BuffStatus,
    val language: List<Language>,
    val vote: VoteResponse?,
)
