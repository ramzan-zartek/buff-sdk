package com.buffup.sdk.ui.compose.buff.common.card

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.isGrid
import com.buffup.sdk.ui.buffs.data.BuffAnswerCardState
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import com.buffup.sdk.ui.buffs.data.BuffAnswerResult
import com.buffup.sdk.ui.buffs.data.resultResolved
import com.buffup.sdk.ui.compose.OvershootEasing
import com.buffup.sdk.ui.compose.animation.*

internal class CardProperties private constructor(
    val answerResult: BuffAnswerResult<*>,
    val stateProgressAnimSpec: TweenPropSpec<Float>,
    val revealSpec: PropMeta<RevealSpec>,
    val flipSpec: PropMeta<FlipSpec>,
    val contentSpec: PropMeta<ContentSpec>,
    val contentAlpha: PropMeta<Float>,
    val stateTextSlideIn: DisappearingVisibilityProps,
    val stateTextFraction: PropMeta<Float>,
    val stateProgressSlideIn: DisappearingVisibilityProps,
) {
    companion object {
        @Composable
        internal fun create(
            answerResult: BuffAnswerResult<*>,
            stateProgressAnimSpec: TweenPropSpec<Float>,
            revealSpec: PropMeta<RevealSpec>,
            flipSpec: PropMeta<FlipSpec>,
            contentSpec: PropMeta<ContentSpec>,
            contentAlpha: PropMeta<Float>,
            stateTextSlideIn: DisappearingVisibilityProps,
            stateTextFraction: PropMeta<Float>,
            stateProgressSlideIn: DisappearingVisibilityProps,
        ) = CardProperties(
            answerResult = answerResult,
            stateProgressAnimSpec = stateProgressAnimSpec,
            revealSpec = revealSpec,
            flipSpec = flipSpec,
            contentSpec = contentSpec,
            contentAlpha = contentAlpha,
            stateTextSlideIn = stateTextSlideIn,
            stateTextFraction = stateTextFraction,
            stateProgressSlideIn = stateProgressSlideIn,
        )

        @Composable
        internal fun generateProperties(
            position: Int,
            answer: BuffAnswerCompiled,
            containerWidth: Dp,
            cardLayout: Layout,
            durationQuestionAnim: Int,
            totalDurationRevealAnim: Int,
            totalDurationFlipAnim: Int,
            tileWidthNormal: Dp,
            tileHeightNormal: Dp,
            tileFooterHeightNormal: Dp,
            tileWidthHighlight: Dp,
            tileHeightHighlight: Dp,
            tileFooterHeightHighlight: Dp
        ): CardProperties {
            val answerResult = answer.result
            val animate: Boolean = answerResult.shouldAnimate
            val lighten: Boolean = answerResult.answerCardState == BuffAnswerCardState.LOWLIGHT
            val highlight: Boolean = answerResult.answerCardState == BuffAnswerCardState.HIGHLIGHT

            val delayFlipAnim: Int
            val delayContentAnim: Int
            if (animate) {
                delayFlipAnim =
                    durationQuestionAnim + integerResource(R.integer.animTime_questionOptionsReveal)
                delayContentAnim =
                    delayFlipAnim + integerResource(R.integer.animTime_questionOptionsFlip)
            } else {
                delayFlipAnim = durationQuestionAnim
                delayContentAnim = delayFlipAnim
            }

            val shortAnimTime = integerResource(android.R.integer.config_shortAnimTime)
            val delayStateTextSlideInAnim: Int = delayContentAnim + shortAnimTime
            val durationStateTextSlideInAnim: Int =
                integerResource(R.integer.animTime_questionOptionStateSlideIn)
            val delayStateTextAnim: Int
            val durationStateTextAnim: Int = answer.attributes.resultsDurationSeconds
            val delayStateProgressSlideInAnim: Int
            val durationStateProgressSlideInAnim: Int =
                integerResource(R.integer.animTime_questionOptionStateSlideOut)
            val delayStateTextSlideOut = integerResource(
                R.integer.animTime_questionOptionStateSlideOutDelay
            )

            val answerResultResolved = answer.resultResolved
            if (answerResultResolved?.showState == true) {
                delayStateTextAnim = delayStateTextSlideInAnim + durationStateTextSlideInAnim
                delayStateProgressSlideInAnim = delayStateTextAnim + delayStateTextSlideOut
            } else {
                delayStateTextAnim = delayStateTextSlideInAnim
                delayStateProgressSlideInAnim = delayStateTextSlideInAnim
            }

            val cardHeightDefault = tileHeightNormal +
                    if (answerResult.showFooter) tileFooterHeightNormal else 0.dp
            val cardHeightHighlight = tileHeightHighlight +
                    if (answerResult.showFooter) tileFooterHeightHighlight else 0.dp
            val isVertical = cardLayout.isGrid()

            return CardProperties.create(
                answerResult = answerResult,
                stateProgressAnimSpec = TweenPropSpec(
                    durationMillis = answer.attributes.summaryDurationSeconds,
                    delayMillis = delayStateProgressSlideInAnim + durationStateProgressSlideInAnim,
                ),
                revealSpec = PropMeta.conditional(
                    baseValue = RevealSpec(
                        card = Reveal(
                            alpha = 1F,
                            scale = 1F,
                            offsetX = 0.dp,
                            offsetY = 0.dp,
                        )
                    ),
                    predicate = animate,
                ) { baseValue ->
                    TargetPropMeta.create(
                        title = "AnswerReveal",
                        initialValue = RevealSpec(
                            card = Reveal(
                                alpha = 1F,
                                scale = 0F,
                                offsetX = 0.dp,
                                offsetY = cardHeightHighlight,
                            )
                        ),
                        targetValue = baseValue,
                        animationSpec = TweenPropSpec(
                            durationMillis = totalDurationRevealAnim,
                            delayMillis = durationQuestionAnim + totalDurationRevealAnim.times(
                                position
                            ),
                            easing = OvershootEasing,
                        ),
                        initializer = GenericProp.default(),
                    )
                },
                flipSpec = PropMeta.conditional(
                    baseValue = FlipSpec(
                        back = Flip(
                            alpha = 0F,
                            rotationX = 0F,
                            rotationY = 180F,
                        ),
                        front = Flip(
                            alpha = 1F,
                            rotationX = 0F,
                            rotationY = 0F,
                        ),
                    ),
                    predicate = animate,
                ) { baseValue ->
                    TargetPropMeta.create(
                        title = "AnswerFlip",
                        initialValue = FlipSpec(
                            back = Flip(
                                alpha = 1F,
                                rotationX = 0F,
                                rotationY = 0F,
                            ),
                            front = Flip(
                                alpha = 0.5F,
                                rotationX = 0F,
                                rotationY = -180F,
                            ),
                        ),
                        targetValue = baseValue,
                        animationSpec = TweenPropSpec(
                            durationMillis = totalDurationFlipAnim,
                            delayMillis = delayFlipAnim + totalDurationFlipAnim.times(position),
                        ),
                        initializer = GenericProp.default(),
                    )
                },
                contentSpec = PropMeta.conditional(
                    baseValue = ContentSpec(
                        box = Size(
                            width = if (isVertical) containerWidth / 2 - 2.5.dp else tileWidthNormal,
                            height = if (isVertical) 36.dp else cardHeightHighlight,
                        ),
                        card = Size(
                            width = if (isVertical) containerWidth / 2 - 2.5.dp else tileWidthNormal,
                            height = if (isVertical) 36.dp else cardHeightDefault,
                        ),
                        footer = tileFooterHeightNormal,
                        paddingHorizontal = (tileWidthHighlight - tileWidthNormal).div(2F),
                        paddingVertical = 0.dp,
                    ),
                    predicate = highlight,
                ) { baseValue ->
                    TargetPropMeta.create(
                        title = "AnswerContent",
                        initialValue = baseValue,
                        targetValue = ContentSpec(
                            box = Size(
                                width = if (isVertical) containerWidth / 2 - 2.5.dp else tileWidthHighlight,
                                height = cardHeightHighlight,
                            ),
                            card = Size(
                                width = if (isVertical) containerWidth / 2 - 2.5.dp else tileWidthNormal,
                                height = if (isVertical) 36.dp else cardHeightDefault,
                            ),
                            footer = tileFooterHeightHighlight,
                            paddingHorizontal = 0.dp,
                            paddingVertical = 0.dp,
                        ),
                        animationSpec = TweenPropSpec(
                            durationMillis = shortAnimTime,
                            delayMillis = delayContentAnim,
                        ),
                        initializer = GenericProp.default(),
                    )
                },
                contentAlpha = PropMeta.conditional(
                    baseValue = 1F,
                    predicate = lighten,
                ) { baseValue ->
                    TargetPropMeta.create(
                        title = "AnswerContentAlpha",
                        initialValue = baseValue,
                        targetValue = 0.4F,
                        animationSpec = TweenPropSpec(
                            durationMillis = 0,
                            delayMillis = delayContentAnim,
                        ),
                        initializer = FloatProp.default(),
                    )
                },
                stateTextSlideIn = DisappearingVisibilityProps.create(
                    visibilityDelayMillis = delayStateTextSlideInAnim,
                    visibilityDurationMillis = delayStateTextSlideOut.takeIf {
                        answerResultResolved?.showPercentage == true
                    },
                    enterAnimDurationMillis = durationStateTextSlideInAnim,
                    exitAnimDurationMillis = durationStateProgressSlideInAnim,
                ),
                stateTextFraction = PropMeta.conditional(
                    baseValue = 1F,
                    predicate = answerResultResolved?.showState == true,
                ) { baseValue ->
                    TargetPropMeta.create(
                        title = "StateText",
                        initialValue = 0F,
                        targetValue = baseValue,
                        animationSpec = TweenPropSpec(
                            durationMillis = durationStateTextAnim,
                            delayMillis = delayStateTextAnim,
                        ),
                        initializer = FloatProp.default(),
                    )
                },
                stateProgressSlideIn = DisappearingVisibilityProps.create(
                    visibilityDelayMillis = delayStateProgressSlideInAnim,
                    visibilityDurationMillis = null,
                    enterAnimDurationMillis = durationStateProgressSlideInAnim,
                    exitAnimDurationMillis = shortAnimTime,
                ),
            )
        }
    }
}
