package com.buffup.sdk.ui.compose.buff.common.card

import androidx.compose.runtime.Composable
import com.buffup.sdk.ui.compose.animation.*
import com.buffup.sdk.ui.compose.animation.AnimatedProp
import com.buffup.sdk.ui.compose.animation.PropTransitionState
import com.buffup.sdk.ui.compose.animation.Reveal
import com.buffup.sdk.ui.compose.animation.TargetPropMeta

internal class RevealSpec(
    val card: Reveal,
) : AnimatedProp<RevealSpec> {
    override fun determineDelta(other: RevealSpec) = RevealSpec(
        card = card.determineDelta(other.card),
    )

    override fun updateAnimation(delta: RevealSpec, fraction: Float) = RevealSpec(
        card = card.updateAnimation(delta.card, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<RevealSpec>,
        transitionState: PropTransitionState<RevealSpec>,
    ) = RevealSpec(
        card = card.updateAsTransformed(animator, transitionState, GenericProp.default()) { card },
    )
}
