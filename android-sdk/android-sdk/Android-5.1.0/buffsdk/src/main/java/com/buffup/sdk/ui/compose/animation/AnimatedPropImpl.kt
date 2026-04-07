package com.buffup.sdk.ui.compose.animation

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

internal class Size(
    val width: Dp,
    val height: Dp,
) : AnimatedProp<Size> {
    override fun determineDelta(other: Size) = Size(
        width = width.determineDelta(other.width),
        height = height.determineDelta(other.height),
    )

    override fun updateAnimation(delta: Size, fraction: Float) = Size(
        width = width.updateAnimation(delta.width, fraction),
        height = height.updateAnimation(delta.height, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<Size>,
        transitionState: PropTransitionState<Size>,
    ): Size {
        val dpAnimationSpec = animator.animationSpec.clone<Dp>().outputSpec
        return Size(
            width = width.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { width },
                target = animator.targetValue.width,
            ),
            height = height.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { height },
                target = animator.targetValue.height,
            ),
        )
    }
}

internal class Flip(
    val alpha: Float,
    val rotationX: Float,
    val rotationY: Float,
) : AnimatedProp<Flip> {
    override fun determineDelta(other: Flip) = Flip(
        alpha = alpha.determineDelta(other.alpha),
        rotationX = rotationX.determineDelta(other.rotationX),
        rotationY = rotationY.determineDelta(other.rotationY),
    )

    override fun updateAnimation(delta: Flip, fraction: Float) = Flip(
        alpha = alpha.updateAnimation(delta.alpha, fraction),
        rotationX = rotationX.updateAnimation(delta.rotationX, fraction),
        rotationY = rotationY.updateAnimation(delta.rotationY, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<Flip>,
        transitionState: PropTransitionState<Flip>,
    ): Flip {
        val floatAnimationSpec = animator.animationSpec.clone<Float>().outputSpec
        return Flip(
            alpha = alpha.updateTransition(
                title = animator.title,
                animationSpec = floatAnimationSpec,
                transitionState = transitionState.transform { alpha },
                target = animator.targetValue.alpha,
            ),
            rotationX = rotationX.updateTransition(
                title = animator.title,
                animationSpec = floatAnimationSpec,
                transitionState = transitionState.transform { rotationX },
                target = animator.targetValue.rotationX,
            ),
            rotationY = rotationY.updateTransition(
                title = animator.title,
                animationSpec = floatAnimationSpec,
                transitionState = transitionState.transform { rotationY },
                target = animator.targetValue.rotationY,
            ),
        )
    }
}

internal open class Reveal(
    val alpha: Float,
    val scale: Float,
    val offsetX: Dp,
    val offsetY: Dp,
) : AnimatedProp<Reveal> {
    override fun determineDelta(other: Reveal) = Reveal(
        alpha = alpha.determineDelta(other.alpha),
        scale = scale.determineDelta(other.scale),
        offsetX = offsetX.determineDelta(other.offsetX),
        offsetY = offsetY.determineDelta(other.offsetY),
    )

    override fun updateAnimation(delta: Reveal, fraction: Float) = Reveal(
        alpha = alpha.updateAnimation(delta.alpha, fraction),
        scale = scale.updateAnimation(delta.scale, fraction),
        offsetX = offsetX.updateAnimation(delta.offsetX, fraction),
        offsetY = offsetY.updateAnimation(delta.offsetY, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<Reveal>,
        transitionState: PropTransitionState<Reveal>,
    ): Reveal {
        val dpAnimationSpec = animator.animationSpec.clone<Dp>().outputSpec
        val floatAnimationSpec = animator.animationSpec.clone<Float>().outputSpec
        return Reveal(
            alpha = alpha.updateTransition(
                title = animator.title,
                animationSpec = floatAnimationSpec,
                transitionState = transitionState.transform { alpha },
                target = animator.targetValue.alpha,
            ),
            scale = scale.updateTransition(
                title = animator.title,
                animationSpec = floatAnimationSpec,
                transitionState = transitionState.transform { scale },
                target = animator.targetValue.scale,
            ),
            offsetX = offsetX.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { offsetX },
                target = animator.targetValue.offsetX,
            ),
            offsetY = offsetY.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { offsetY },
                target = animator.targetValue.offsetY,
            ),
        )
    }
}
