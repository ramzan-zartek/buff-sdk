package com.buffup.sdk.data.api.models.voteable

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

internal enum class AnswerInterface {
    @StringEnumValue(value = "ANSWER_INTERFACE_PICK_ONE")
    PICK_ONE,

    @StringEnumValue(value = "ANSWER_INTERFACE_DISCRETE_SLIDER")
    DISCRETE_SLIDER,

    @StringEnumValue(value = "ANSWER_INTERFACE_STAR_SELECT")
    STAR_SELECT,

    @StringEnumValue(value = "ANSWER_INTERFACE_UNSPECIFIED")
    UNSPECIFIED;
}

internal class AnswerInterfaceAdapter : SerializableStringEnum<AnswerInterface> {
    override fun parse(input: String?): AnswerInterface {
        return input.parseAsEnum<AnswerInterface>() ?: AnswerInterface.UNSPECIFIED
    }
}
