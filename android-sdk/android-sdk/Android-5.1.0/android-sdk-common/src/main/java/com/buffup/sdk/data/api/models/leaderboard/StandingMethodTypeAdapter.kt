package com.buffup.sdk.data.api.models.leaderboard

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.parseAsEnum

internal class StandingMethodTypeAdapter : SerializableStringEnum<StandingMethod> {
    override fun parse(input: String?): StandingMethod {
        return input.parseAsEnum<StandingMethod>() ?: StandingMethod.NOT_PRESENT
    }
}
