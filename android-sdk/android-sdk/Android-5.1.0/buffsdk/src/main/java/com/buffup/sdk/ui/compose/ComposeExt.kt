package com.buffup.sdk.ui.compose

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Easing
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

val OvershootEasing: Easing = Easing { OvershootInterpolator().getInterpolation(it) }

@Suppress("FunctionName")
fun TopStartRoundedCornerShape(
    topStartCornerRadius: Dp = 4.dp,
) = RectangleShape // TODO shape does not appear correct, fix later

fun String.maxLength(limit: Int, ellipsis: Boolean = true): String {
    val ellipsisChars = if (ellipsis) "..." else ""
    val maxLimit = limit + ellipsisChars.length
    return if (length > maxLimit) "${substring(0, min(maxLimit, length))}$ellipsisChars"
    else substring(0, min(maxLimit, length))
}
