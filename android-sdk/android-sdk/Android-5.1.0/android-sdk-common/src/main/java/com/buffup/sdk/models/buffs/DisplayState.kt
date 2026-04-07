package com.buffup.sdk.models.buffs

import com.buffup.sdk.BuffSdk
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled

internal data class DisplayState(
    val buffCompiled: AnyBuffCompiled?,
    val displayTimer: Boolean = true,
    val displayClose: Boolean = true,
    val editable: Boolean = !BuffSdk.isTvMode,
    val bonusPoints: Int? = null,
    val updatedAnswers: List<BuffAnswerCompiled>? = null,
)
