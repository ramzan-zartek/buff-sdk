package com.buffup.sdk.data.api.models.voteable

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

internal enum class VoteState {
    @StringEnumValue("VOTE_STATE_COUNTED")
    COUNTED,

    @StringEnumValue("VOTE_STATE_PENDING")
    PENDING,

    @StringEnumValue("VOTE_STATE_REJECTED")
    REJECTED,

    @StringEnumValue("VOTE_STATE_UNSPECIFIED")
    UNSPECIFIED;
}

internal class VoteStateAdapter : SerializableStringEnum<VoteState> {
    override fun parse(input: String?): VoteState {
        return input.parseAsEnum<VoteState>() ?: VoteState.UNSPECIFIED
    }
}
