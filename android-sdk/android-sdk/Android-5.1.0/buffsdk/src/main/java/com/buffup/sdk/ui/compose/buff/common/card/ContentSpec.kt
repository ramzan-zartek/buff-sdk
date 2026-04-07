package com.buffup.sdk.ui.compose.buff.common.card

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.buffup.sdk.ui.compose.animation.*
import com.buffup.sdk.ui.compose.animation.PropTransitionState
import com.buffup.sdk.ui.compose.animation.TargetPropMeta
import com.buffup.sdk.ui.compose.animation.determineDelta
import com.buffup.sdk.ui.compose.animation.updateAnimation

internal class ContentSpec(
    val box: Size,
    val card: Size,
    val footer: Dp,
    val paddingHorizontal: Dp,
    val paddingVertical: Dp,
) : AnimatedProp<ContentSpec> {
    override fun determineDelta(other: ContentSpec) = ContentSpec(
        box = box.determineDelta(other.box),
        card = card.determineDelta(other.card),
        footer = footer.determineDelta(other.footer),
        paddingHorizontal = paddingHorizontal.determineDelta(other.paddingHorizontal),
        paddingVertical = paddingVertical.determineDelta(other.paddingVertical),
    )

    override fun updateAnimation(delta: ContentSpec, fraction: Float) = ContentSpec(
        box = box.updateAnimation(delta.box, fraction),
        card = card.updateAnimation(delta.card, fraction),
        footer = footer.updateAnimation(delta.footer, fraction),
        paddingHorizontal = paddingHorizontal.updateAnimation(delta.paddingHorizontal, fraction),
        paddingVertical = paddingVertical.updateAnimation(delta.paddingVertical, fraction),
    )

    @Composable
    override fun updateTransition(
        animator: TargetPropMeta<ContentSpec>,
        transitionState: PropTransitionState<ContentSpec>,
    ): ContentSpec {
        val dpAnimationSpec = animator.animationSpec.clone<Dp>().outputSpec
        return ContentSpec(
            box = box.updateAsTransformed(animator, transitionState, GenericProp.default()) { box },
            card = card.updateAsTransformed(
                animator,
                transitionState,
                GenericProp.default()
            ) { card },
            footer = footer.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { footer },
                target = animator.targetValue.footer,
            ),
            paddingHorizontal = paddingHorizontal.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { paddingHorizontal },
                target = animator.targetValue.paddingHorizontal,
            ),
            paddingVertical = paddingVertical.updateTransition(
                title = animator.title,
                animationSpec = dpAnimationSpec,
                transitionState = transitionState.transform { paddingVertical },
                target = animator.targetValue.paddingVertical,
            ),
        )
    }
}
