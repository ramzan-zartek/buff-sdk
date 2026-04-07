package com.buffup.sdk.ui.compose.animation

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween

internal abstract class PropAnimSpec<Input, Output>(
    val inputSpec: FiniteAnimationSpec<Input>,
    val outputSpec: FiniteAnimationSpec<Output>,
) {
    abstract fun <T> clone(): PropAnimSpec<Input, T>

    companion object {
        fun <Output> generateDefault(): PropAnimSpec<Float, Output> = TweenPropSpec()
    }
}

internal class SnapPropSpec<Output>(
    val delayMillis: Int = 0,
) : PropAnimSpec<Float, Output>(
    inputSpec = snap(delayMillis = delayMillis),
    outputSpec = snap(delayMillis = delayMillis),
) {
    override fun <T> clone() = SnapPropSpec<T>(
        delayMillis = delayMillis,
    )
}

internal class TweenPropSpec<Output>(
    val durationMillis: Int = 200,
    val delayMillis: Int = 0,
    val easing: Easing = LinearEasing,
) : PropAnimSpec<Float, Output>(
    inputSpec = tween(
        durationMillis = durationMillis,
        delayMillis = delayMillis,
        easing = easing,
    ),
    outputSpec = tween(
        durationMillis = durationMillis,
        delayMillis = delayMillis,
        easing = easing,
    ),
) {
    override fun <T> clone() = TweenPropSpec<T>(
        durationMillis = durationMillis,
        delayMillis = delayMillis,
        easing = easing,
    )
}
