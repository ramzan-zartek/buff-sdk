package com.buffup.sdk.ui.compose.decor

import android.content.Context
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import kotlin.math.roundToInt

internal data class DpMargins(
    val start: Dp = 0.dp,
    val top: Dp = 0.dp,
    val end: Dp = 0.dp,
    val bottom: Dp = 0.dp,
)

internal data class PercentageMargins(
    val horizontalOffset: Float = 0F,
    val verticalOffset: Float = 0F,
)

internal data class ContentPlacement(
    val percentageMargins: PercentageMargins,
    val horizontalAlignment: HorizontalAlignment,
    val verticalAlignment: VerticalAlignment
)

@Composable
internal fun PercentageMargins.dp(
    horizontalAlignment: HorizontalAlignment,
    verticalAlignment: VerticalAlignment,
    containerWidth: Float,
    containerHeight: Float
): DpMargins {
    val density = LocalDensity.current
    return dp(
        horizontalAlignment = horizontalAlignment,
        verticalAlignment = verticalAlignment,
        containerWidth = containerWidth,
        containerHeight = containerHeight
    ) { value -> with(density) { value.toDp() } }
}

@Composable
internal fun PercentageMargins.dp(
    horizontalAlignment: HorizontalAlignment,
    verticalAlignment: VerticalAlignment,
): DpMargins {
    val density = LocalDensity.current
    return dp(
        horizontalAlignment = horizontalAlignment,
        verticalAlignment = verticalAlignment,
    ) { value -> with(density) { value.toDp() } }
}

internal fun PercentageMargins.dp(
    horizontalAlignment: HorizontalAlignment,
    verticalAlignment: VerticalAlignment,
    containerWidth: Float = Resources.getSystem().displayMetrics.widthPixels.toFloat(),
    containerHeight: Float = Resources.getSystem().displayMetrics.heightPixels.toFloat(),
    pxToDp: (Int) -> Dp
): DpMargins {
    val horizontalMarginPx = horizontalOffset.div(other = 100F).coerceIn(0F, 1F).times(containerWidth)
    val horizontalMargin = if (horizontalMarginPx.isFinite()) {
        pxToDp(horizontalMarginPx.roundToInt())
    } else {
        0.dp
    }
    val verticalMarginPx = verticalOffset.div(other = 100F).coerceIn(0F, 1F).times(containerHeight)
    val verticalMargin = if (verticalMarginPx.isFinite()) {
        pxToDp(verticalMarginPx.roundToInt())
    } else {
        0.dp
    }
    return DpMargins(
        start = when (horizontalAlignment) {
            HorizontalAlignment.LEFT -> horizontalMargin
            HorizontalAlignment.RIGHT, HorizontalAlignment.UNSPECIFIED -> 0.dp
        },
        top = when (verticalAlignment) {
            VerticalAlignment.TOP -> verticalMargin
            VerticalAlignment.BOTTOM, VerticalAlignment.UNSPECIFIED -> 0.dp
        },
        end = when (horizontalAlignment) {
            HorizontalAlignment.RIGHT -> horizontalMargin
            HorizontalAlignment.LEFT, HorizontalAlignment.UNSPECIFIED -> 0.dp
        },
        bottom = when (verticalAlignment) {
            VerticalAlignment.BOTTOM -> verticalMargin
            VerticalAlignment.TOP, VerticalAlignment.UNSPECIFIED -> 0.dp
        },
    )
}
