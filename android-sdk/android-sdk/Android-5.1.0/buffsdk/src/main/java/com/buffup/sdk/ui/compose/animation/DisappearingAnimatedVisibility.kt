package com.buffup.sdk.ui.compose.animation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay

@Composable
internal fun DisappearingAnimatedVisibility(
    modifier: Modifier = Modifier,
    props: DisappearingVisibilityProps,
    enter: EnterTransition,
    exit: ExitTransition,
    label: String = "DisappearingAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(props.visibilityDelayMillis)
        visible = true
        props.visibilityDurationMillis?.let { duration ->
            delay(duration)
            visible = false
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.then(Modifier.clipToBounds()),
        enter = enter,
        exit = exit,
        label = label,
        content = content,
    )
}

internal class DisappearingVisibilityProps private constructor(
    val visibilityDelayMillis: Long = 0,
    val visibilityDurationMillis: Long? = 0,
    val enterAnimationSpec: FiniteAnimationSpec<IntOffset>,
    val exitAnimationSpec: FiniteAnimationSpec<IntOffset>,
) {
    companion object {
        fun create(
            visibilityDelayMillis: Int,
            visibilityDurationMillis: Int?,
            enterAnimDurationMillis: Int,
            exitAnimDurationMillis: Int = enterAnimDurationMillis / 2,
            enterAnimEasing: Easing = LinearEasing,
            exitAnimEasing: Easing = enterAnimEasing,
        ) = DisappearingVisibilityProps(
            visibilityDelayMillis = visibilityDelayMillis.toLong(),
            visibilityDurationMillis = visibilityDurationMillis?.toLong(),
            enterAnimationSpec = tween(
                durationMillis = enterAnimDurationMillis,
                delayMillis = 0,
                easing = enterAnimEasing,
            ),
            exitAnimationSpec = tween(
                durationMillis = exitAnimDurationMillis,
                delayMillis = 0,
                easing = exitAnimEasing,
            ),
        )
    }
}
