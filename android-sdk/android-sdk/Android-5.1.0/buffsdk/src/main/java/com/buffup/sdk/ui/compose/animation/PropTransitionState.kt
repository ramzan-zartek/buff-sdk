package com.buffup.sdk.ui.compose.animation

import androidx.compose.animation.core.Transition

internal class PropTransitionState<Property>(
    val transition: Transition<PropAnimState>,
    val fraction: Float,
    val delta: Property,
)

internal inline fun <T, R> PropTransitionState<T>.transform(
    crossinline transform: T.() -> R,
) = PropTransitionState(
    transition = transition,
    fraction = fraction,
    delta = transform.invoke(delta),
)
