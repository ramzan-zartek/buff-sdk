package com.buffup.sdk.ui.compose.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.updateTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp

@Composable
private fun createVectorAnimation(
    initialValue: Float = 0F,
    targetValue: Float = 1F,
    propAnimSpec: PropAnimSpec<Float, *>,
): Animatable<Float, AnimationVector1D> {
    val animatedValue = remember { Animatable(initialValue) }
    LaunchedEffect(animatedValue) {
        animatedValue.animateTo(
            targetValue = targetValue,
            animationSpec = propAnimSpec.inputSpec,
        )
    }
    return animatedValue
}

@Composable
private inline fun <T> TargetPropMeta<T>.updateAnimation(
    crossinline determineDelta: T.(T) -> T,
    crossinline animate: T.(T, Float) -> T,
): T {
    val delta = targetValue.determineDelta(initialValue)
    val animated = createVectorAnimation(propAnimSpec = animationSpec)
    return initialValue.animate(delta, animated.value)
}

@Composable
private inline fun <T> TargetPropMeta<T>.updateTransition(
    crossinline determineDelta: T.(T) -> T,
    crossinline transform: @Composable Transition<PropAnimState>.(Float, T) -> T,
): T {
    val transitionState = createVectorAnimation(propAnimSpec = animationSpec)
    val propState = when (transitionState.value) {
        1F -> PropAnimState.DISPLAY
        0F -> PropAnimState.IDLE
        else -> PropAnimState.ANIMATE
    }
    val delta = targetValue.determineDelta(initialValue)
    val transition = updateTransition(targetState = propState, label = title)
    return transform.invoke(transition, transitionState.value, delta)
}

internal sealed interface TargetPropInitializer<Property> {
    @Composable
    fun animated(meta: TargetPropMeta<Property>): Property
}

internal object DpProp {
    private object Animator : TargetPropInitializer<Dp> {
        @Composable
        override fun animated(meta: TargetPropMeta<Dp>): Dp = meta.updateAnimation(
            determineDelta = { other -> determineDelta(other) },
            animate = { delta, fraction -> updateAnimation(delta, fraction) },
        )
    }

    private object Transition : TargetPropInitializer<Dp> {
        @Composable
        override fun animated(meta: TargetPropMeta<Dp>): Dp = meta.updateTransition(
            determineDelta = { other -> minus(other) },
        ) { fraction, delta ->
            return@updateTransition meta.initialValue.updateTransition(
                title = meta.title,
                animationSpec = meta.animationSpec.outputSpec,
                transitionState = PropTransitionState(
                    transition = this,
                    fraction = fraction,
                    delta = delta,
                ),
                target = meta.targetValue,
            )
        }
    }

    fun default(): TargetPropInitializer<Dp> = Animator
}

internal object FloatProp {
    private object Animator : TargetPropInitializer<Float> {
        @Composable
        override fun animated(meta: TargetPropMeta<Float>): Float = meta.updateAnimation(
            determineDelta = { other -> determineDelta(other) },
            animate = { delta, fraction -> updateAnimation(delta, fraction) },
        )
    }

    private object Transition : TargetPropInitializer<Float> {
        @Composable
        override fun animated(meta: TargetPropMeta<Float>): Float = meta.updateTransition(
            determineDelta = { other -> minus(other) },
        ) { fraction, delta ->
            return@updateTransition meta.initialValue.updateTransition(
                title = meta.title,
                animationSpec = meta.animationSpec.outputSpec,
                transitionState = PropTransitionState(
                    transition = this,
                    fraction = fraction,
                    delta = delta,
                ),
                target = meta.targetValue,
            )
        }
    }

    fun default(): TargetPropInitializer<Float> = Animator
}

internal object GenericProp {
    private class Animator<Property> :
        TargetPropInitializer<Property> where Property : AnimatedProp<Property> {
        @Composable
        override fun animated(meta: TargetPropMeta<Property>): Property {
            return meta.updateAnimation(
                determineDelta = { other -> determineDelta(other) },
                animate = { delta, fraction -> updateAnimation(delta, fraction) },
            )
        }
    }

    private class Transition<Property> :
        TargetPropInitializer<Property> where Property : AnimatedProp<Property> {
        @Composable
        override fun animated(meta: TargetPropMeta<Property>): Property {
            return meta.updateTransition(
                determineDelta = { other -> determineDelta(other) },
            ) { fraction, delta ->
                return@updateTransition meta.initialValue.updateTransition(
                    animator = meta,
                    transitionState = PropTransitionState(
                        transition = this,
                        fraction = fraction,
                        delta = delta,
                    ),
                )
            }
        }
    }

    fun <T> default(): TargetPropInitializer<T> where T : AnimatedProp<T> = Animator()
}
