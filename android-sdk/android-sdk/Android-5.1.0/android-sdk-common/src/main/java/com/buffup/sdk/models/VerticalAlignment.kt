package com.buffup.sdk.models

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

enum class VerticalAlignment(val number: Int) {
    @StringEnumValue(value = "UNSPECIFIED")
    UNSPECIFIED(number = 0),

    @StringEnumValue(value = "TOP")
    TOP(number = 1),

    @StringEnumValue(value = "BOTTOM")
    BOTTOM(number = 2);

    fun reverse(): VerticalAlignment {
        return when (this) {
            UNSPECIFIED -> UNSPECIFIED
            TOP -> BOTTOM
            BOTTOM -> TOP
        }
    }

    companion object {
        fun parse(number: Int) = values().first { value -> value.number == number }
    }
}

class VerticalAlignmentAdapter : SerializableStringEnum<VerticalAlignment> {
    override fun parse(input: String?): VerticalAlignment {
        return input.parseAsEnum<VerticalAlignment>() ?: VerticalAlignment.UNSPECIFIED
    }
}
