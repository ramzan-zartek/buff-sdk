package com.buffup.sdk.ui.compose.buff.common.card

class ExpandableValue<T>(
    val collapsed: T,
    val expanded: T
) {

    fun getValue(expanded: Boolean): T {
        return if (expanded) this.expanded else collapsed
    }
}
