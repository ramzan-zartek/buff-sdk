package com.buffup.sdk.ui.compose.buff.common.card

import androidx.compose.runtime.Composable
import com.buffup.sdk.ui.compose.animation.*
import com.buffup.sdk.ui.compose.animation.AnimatedProp
import com.buffup.sdk.ui.compose.animation.Flip
import com.buffup.sdk.ui.compose.animation.PropTransitionState
import com.buffup.sdk.ui.compose.animation.TargetPropMeta

internal class FlipSpec(
    val back: Flip,
    val front: Flip,
) : AnimatedProp<FlipSpec> {
    override fun determineDelta(other: FlipSpec) = FlipSpec(
        back = back.determineDelta(other.back),
        front = front.determineDelta(other.front),
    )

    override fun updateAnimation(delta: FlipSpec, fraction: Float) = FlipSpec(
        back = back.updateAnimation(delta.back, fraction),
        front = front.updateAnimation(delta.front, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<FlipSpec>,
        transitionState: PropTransitionState<FlipSpec>,
    ) = FlipSpec(
        back = back.updateAsTransformed(animator, transitionState, GenericProp.default()) { back },
        front = front.updateAsTransformed(
            animator,
            transitionState,
            GenericProp.default()
        ) { front },
    )
}
