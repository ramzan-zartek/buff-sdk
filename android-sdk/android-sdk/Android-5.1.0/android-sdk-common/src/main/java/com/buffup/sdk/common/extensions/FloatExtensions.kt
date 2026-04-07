package com.buffup.sdk.common.extensions

import androidx.annotation.IntRange
import kotlin.math.roundToInt

internal fun Float.roundToDecimalPlaces(@IntRange(from = 0, to = 8) decimals: Int): Float {
    return (this * decimals).roundToInt() / decimals.toFloat()
}
