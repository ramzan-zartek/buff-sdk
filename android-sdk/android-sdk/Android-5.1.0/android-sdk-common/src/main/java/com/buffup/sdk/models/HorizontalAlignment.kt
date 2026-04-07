package com.buffup.sdk.models

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

enum class HorizontalAlignment(val number: Int) {
    @StringEnumValue(value = "UNSPECIFIED")
    UNSPECIFIED(number = 0),

    @StringEnumValue(value = "LEFT")
    LEFT(number = 1),

    @StringEnumValue(value = "RIGHT")
    RIGHT(number = 2);

    fun reverse(): HorizontalAlignment {
        return when (this) {
            UNSPECIFIED -> UNSPECIFIED
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
    }

    companion object {
        fun parse(number: Int) = values().first { value -> value.number == number }
    }
}

class HorizontalAlignmentAdapter : SerializableStringEnum<HorizontalAlignment> {
    override fun parse(input: String?): HorizontalAlignment {
        return input.parseAsEnum<HorizontalAlignment>() ?: HorizontalAlignment.UNSPECIFIED
    }
}
