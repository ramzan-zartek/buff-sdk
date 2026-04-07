package com.buffup.sdk.data.api.models.voteable

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

internal enum class Layout {
    @StringEnumValue(value = "VOTEABLE_LAYOUT_VERTICAL")
    VERTICAL,

    @StringEnumValue(value = "VOTEABLE_LAYOUT_HORIZONTAL")
    HORIZONTAL
}

internal class LayoutAdapter : SerializableStringEnum<Layout> {
    override fun parse(input: String?): Layout {
        return input.parseAsEnum<Layout>() ?: Layout.HORIZONTAL
    }
}

internal fun Layout.isGrid(): Boolean {
    return this == Layout.VERTICAL
}

internal fun Layout.isHorizontal(): Boolean {
    return this == Layout.HORIZONTAL
}
