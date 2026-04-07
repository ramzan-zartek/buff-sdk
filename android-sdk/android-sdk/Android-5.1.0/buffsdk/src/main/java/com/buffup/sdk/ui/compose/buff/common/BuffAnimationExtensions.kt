package com.buffup.sdk.ui.compose.buff.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.util.fastForEach
import com.buffup.sdk.common.Constants.Animation
import kotlin.math.abs

@Composable
internal fun Transition<Boolean>.animateExpandedDp(
    label: String,
    collapsedValue: Dp,
    expandedValue: Dp
): State<Dp> {
    return this.animateDp(
        transitionSpec = { tween(Animation.EXPAND_ANIMATION_DURATION) },
        label = label,
        targetValueByState = { isExpanded ->
            if (isExpanded) expandedValue else collapsedValue
        }
    )
}

@Composable
internal fun Transition<Boolean>.animateExpandedTextUnit(
    label: String,
    collapsedValue: TextUnit,
    expandedValue: TextUnit
): State<Float> {
    return this.animateFloat(
        transitionSpec = { tween(Animation.EXPAND_ANIMATION_DURATION) },
        label = label,
        targetValueByState = { isExpanded ->
            if (isExpanded) expandedValue.value else collapsedValue.value
        }
    )
}

@Composable
internal fun Transition<Boolean>.animateExpandedSize(
    label: String,
    collapsedValue: Size,
    expandedValue: Size
): State<Size> {
    return this.animateSize(
        transitionSpec = { tween(Animation.EXPAND_ANIMATION_DURATION) },
        label = label,
        targetValueByState = { isExpanded ->
            if (isExpanded) expandedValue else collapsedValue
        }
    )
}

@Composable
internal fun Modifier.pinchToZoom(
    isZoomed: () -> Boolean,
    targetWidth: Dp,
    onPinch: () -> Unit
): Modifier {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val doesFit = screenWidth.dp >= targetWidth
    if (doesFit) {
        return pointerInput(Unit) {
            forEachGesture {
                awaitPointerEventScope {
                    var zoom = 1f
                    var pastTouchSlop = false
                    val touchSlop = viewConfiguration.touchSlop

                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.fastAny { it.isConsumed }
                        if (!canceled) {
                            val zoomChange = event.calculateZoom()
                            if (!pastTouchSlop) {
                                zoom *= zoomChange
                                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                val zoomMotion = abs(1 - zoom) * centroidSize
                                if (zoomMotion > touchSlop) {
                                    pastTouchSlop = true
                                }
                            }

                            if (pastTouchSlop) {
                                if (zoomChange != 1f) {
                                    val zoomedOutWhileZoomedIn = isZoomed() && zoom < 1
                                    val zoomedInWhileZoomedOut = !isZoomed() && zoom > 1
                                    if (zoomedOutWhileZoomedIn || zoomedInWhileZoomedOut) {
                                        onPinch.invoke()
                                        event.changes.fastForEach {
                                            if (it.positionChanged()) {
                                                it.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } while (!canceled && event.changes.fastAny { it.pressed })
                }
            }
        }
    }
    return this
}
