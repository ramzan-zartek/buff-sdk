package com.buffup.sdk.data.api.models.voteable

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

internal enum class Lifecycle {
    @StringEnumValue(value = "VOTEABLE_LIFECYCLE_POLL")
    POLL,

    @StringEnumValue(value = "VOTEABLE_LIFECYCLE_POPULAR_VOTE")
    POPULAR_VOTE,

    @StringEnumValue(value = "VOTEABLE_LIFECYCLE_PREDICTION")
    PREDICTION,

    @StringEnumValue(value = "VOTEABLE_LIFECYCLE_QUIZ")
    QUIZ,

    @StringEnumValue(value = "VOTEABLE_LIFECYCLE_UNSPECIFIED")
    UNSPECIFIED;
}

internal class LifecycleAdapter : SerializableStringEnum<Lifecycle> {
    override fun parse(input: String?): Lifecycle {
        return input.parseAsEnum<Lifecycle>() ?: Lifecycle.UNSPECIFIED
    }
}
