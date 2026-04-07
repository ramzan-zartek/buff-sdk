package com.buffup.sdk.ui.compose.animation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp

internal fun Dp.determineDelta(other: Dp): Dp = minus(other)

internal fun Dp.updateAnimation(
    delta: Dp,
    fraction: Float,
): Dp = plus(delta.times(fraction))

@Composable
internal fun Dp.updateTransition(
    title: String,
    animationSpec: FiniteAnimationSpec<Dp>,
    transitionState: PropTransitionState<Dp>,
    target: Dp,
): Dp {
    val targetProperty = transitionState.transition.animateDp(
        transitionSpec = { animationSpec },
        label = title,
    ) { state ->
        when (state) {
            PropAnimState.IDLE -> this
            PropAnimState.DISPLAY -> target
            else -> plus(transitionState.delta.times(transitionState.fraction))
        }
    }
    return remember(transitionState.transition) { targetProperty }.value
}

internal fun Float.determineDelta(other: Float): Float = minus(other)

internal fun Float.updateAnimation(
    delta: Float,
    fraction: Float,
): Float = plus(delta.times(fraction))

@Composable
internal fun Float.updateTransition(
    title: String,
    animationSpec: FiniteAnimationSpec<Float>,
    transitionState: PropTransitionState<Float>,
    target: Float,
): Float {
    val targetProperty = transitionState.transition.animateFloat(
        transitionSpec = { animationSpec },
        label = title,
    ) { state ->
        when (state) {
            PropAnimState.IDLE -> this
            PropAnimState.DISPLAY -> target
            else -> plus(transitionState.delta.times(transitionState.fraction))
        }
    }
    return remember(transitionState.transition) { targetProperty }.value
}
