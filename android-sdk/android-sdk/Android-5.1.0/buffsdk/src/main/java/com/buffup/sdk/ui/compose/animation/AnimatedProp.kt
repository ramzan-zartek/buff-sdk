package com.buffup.sdk.ui.compose.animation

import androidx.compose.runtime.Composable

internal interface AnimatedProp<Property> {
    fun determineDelta(other: Property): Property
    fun updateAnimation(delta: Property, fraction: Float): Property

    @Composable
    fun updateTransition(
        animator: TargetPropMeta<Property>,
        transitionState: PropTransitionState<Property>,
    ): Property
}

@Composable
internal inline fun <T, R> AnimatedProp<R>.updateAsTransformed(
    animator: TargetPropMeta<T>,
    transitionState: PropTransitionState<T>,
    initializer: TargetPropInitializer<R>,
    crossinline transform: T.() -> R,
): R where T : AnimatedProp<T> = updateTransition(
    animator.transform(initializer, transform), transitionState.transform(transform),
)
