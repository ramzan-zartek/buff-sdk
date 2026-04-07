package com.buffup.sdk.models.buffs

import com.buffup.sdk.data.api.models.voteable.LocalisationTextColored

internal data class BuffAnswerContent(
    val answerId: String,
    val option: List<LocalisationTextColored>,
    val points: Int,
    val isCorrect: Boolean,
    val votesCounted: Int,
    val backgroundColor: Int?,
    val foregroundColor: Int?,
)
