package com.buffup.sdk.data.api.models.util

import com.buffup.sdk.common.Constants
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.socket.SocketEvent
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.common.Language

internal fun <T : Localisation> List<T>.resolve(
    language: Language,
    fallbackLanguage: Language = Constants.Language.Fallback,
): T = find { item -> item.language == language }
    ?: find { item -> item.language == fallbackLanguage }
    ?: firstOrNull()
    ?: throw RuntimeException("Localisation must not be empty")

internal val SocketEvent.asBuffStatus: BuffStatus?
    get() = when (this) {
        SocketEvent.ANNOUNCEMENT_OPEN -> BuffStatus.ANNOUNCEMENT
        SocketEvent.VOTEABLE_CLOSE -> BuffStatus.EXPIRED_REPORT
        SocketEvent.VOTEABLE_OPEN -> BuffStatus.QUESTION
        SocketEvent.VOTEABLE_RESOLVE -> BuffStatus.ANSWER_REPORT
        SocketEvent.ANNOUNCE_STREAM_WINNER -> BuffStatus.STREAM_WINNER_ANNOUNCEMENT
        SocketEvent.STREAM_CONFIG_UPDATE -> null
        SocketEvent.UNSPECIFIED -> null
        else -> null
    }

internal val BuffStatus.asSocketEvent: SocketEvent
    get() = when (this) {
        BuffStatus.QUESTION -> SocketEvent.VOTEABLE_OPEN
        BuffStatus.EXPIRED_REPORT -> SocketEvent.VOTEABLE_CLOSE
        BuffStatus.ANSWER_REPORT -> SocketEvent.VOTEABLE_RESOLVE
        BuffStatus.ANNOUNCEMENT -> SocketEvent.ANNOUNCEMENT_OPEN
        BuffStatus.STREAM_WINNER_ANNOUNCEMENT -> SocketEvent.ANNOUNCE_STREAM_WINNER
    }
