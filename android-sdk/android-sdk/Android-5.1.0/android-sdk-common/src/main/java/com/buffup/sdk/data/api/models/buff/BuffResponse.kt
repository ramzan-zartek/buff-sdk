package com.buffup.sdk.data.api.models.buff

import com.buffup.sdk.models.common.Language

sealed interface BuffResponse {
    var gameId: String
    val buffId: String
    val localisations: List<Language>
}
