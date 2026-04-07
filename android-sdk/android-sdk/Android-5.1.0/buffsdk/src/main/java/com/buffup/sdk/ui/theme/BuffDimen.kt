package com.buffup.sdk.ui.theme

import androidx.compose.ui.unit.Dp

data class BuffDimen(
    val horizontal: Dp,
    val vertical: Dp = horizontal
)

fun Dp.toBuffDimen() = BuffDimen(this)

fun Pair<Dp, Dp>.toBuffDimen() = BuffDimen(this.first, this.second)
