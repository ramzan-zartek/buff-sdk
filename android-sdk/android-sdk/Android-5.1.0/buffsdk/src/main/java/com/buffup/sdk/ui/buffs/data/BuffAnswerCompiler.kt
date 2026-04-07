package com.buffup.sdk.ui.buffs.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.toColorIntNonEmpty
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.data.api.models.voteable.VoteResponse
import com.buffup.sdk.data.api.models.voteable.VoteableEngagementResponse
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.getPointsSuffix
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient
import com.buffup.sdk.ui.theme.asGradient
import kotlin.math.roundToInt

internal data class BuffAnswerCompiled(
    val attributes: BuffAnswerAttributes,
    val content: BuffAnswerContent,
    val result: BuffAnswerResult<*>,
)

internal val BuffAnswerCompiled.resultNotResolved: BuffAnswerResult.NotResolved?
    get() = result as? BuffAnswerResult.NotResolved
internal val BuffAnswerCompiled.resultResolved: BuffAnswerResult.Resolved?
    get() = result as? BuffAnswerResult.Resolved

internal fun BuffAnswerCompiled.recompile(
    answerState: BuffAnswerNotResolvedState,
    isLiveBuff: Boolean,
    isGridBuff: Boolean
) = copy(
    result = (result as? BuffAnswerResult.NotResolved)?.copy(
        shouldAnimate = false,
        isSelected = answerState == BuffAnswerNotResolvedState.SELECTED,
        answerState = answerState,
        answerCardState = answerState.getAnswerCardState(shouldAnimate = false, isLiveBuff),
        strokeColor = if (answerState == BuffAnswerNotResolvedState.SELECTED) {
            result.selectedStateStrokeColor
        } else {
            result.unselectedStateStrokeColor
        },
        footerStateText = if (answerState == BuffAnswerNotResolvedState.SELECTED && isGridBuff.not()) {
            result.yourPickText
        } else {
            result.footerStateText
        },
        footerStateTextBackgroundColor = if (answerState == BuffAnswerNotResolvedState.SELECTED) {
            result.selectedStateStrokeColor
        } else {
            result.unselectedStateStrokeColor
        }
    ) ?: result
)

internal fun BuffAnswerCompiled.recompile(
    shouldAnimate: Boolean,
    isLiveBuff: Boolean
) = copy(
    result = when (result) {
        is BuffAnswerResult.NotResolved -> result.copy(
            shouldAnimate = shouldAnimate,
            answerCardState = result.answerState.getAnswerCardState(
                shouldAnimate = shouldAnimate,
                isLiveBuff = isLiveBuff
            ),
        )
        is BuffAnswerResult.Resolved -> result.copy(
            shouldAnimate = shouldAnimate,
        )
    },
)

internal fun BuffAnswerCompiled.recompile(
    engagement: VoteableEngagementResponse
): BuffAnswerCompiled {
    return (result as? BuffAnswerResult.NotResolved)?.let {
        val liveAnswersFooterDescriptor = it.liveAnswersFooterDescriptor
        val footerValues = getFooterValues(it, engagement)
        val footerBackgroundColor = liveAnswersFooterDescriptor.strokeColor
        val footerStateTextBackgroundColor = liveAnswersFooterDescriptor.strokeColor
        return this.copy(
            result = it.copy(
                footerValues = footerValues,
                footerBackgroundColor = footerBackgroundColor,
                footerStateTextBackgroundColor = footerStateTextBackgroundColor,
                liveMode = true
            )
        )
    } ?: this
}

internal class BuffAnswerAttributes(
    val isSelectable: Boolean,
    val summaryDurationSeconds: Int,
    val resultsDurationSeconds: Int,
)

internal sealed class BuffAnswerResult<State> {
    abstract val answerId: String
    abstract val shouldAnimate: Boolean
    abstract val isSelected: Boolean
    abstract val showFooter: Boolean
    abstract val imageURL: String?
    abstract val text: String
    abstract val answerState: State
    abstract val points: Int
    abstract val backgroundColor: Int?
    abstract val foregroundColor: Int?
    abstract val answerCardState: BuffAnswerCardState
    abstract val strokeColor: Color
    abstract val footerBackgroundColor: Color
    abstract val footerStateTextBackgroundColor: Color
    abstract val footerStateTextColor: Color
    abstract val footerStateText: String?
    abstract val footerStateTextSubscript: String?
    abstract val footerStateIconRes: Int?

    data class NotResolved(
        override val answerId: String,
        override val shouldAnimate: Boolean,
        override val isSelected: Boolean,
        override val showFooter: Boolean,
        override val imageURL: String?,
        override val text: String,
        override val answerState: BuffAnswerNotResolvedState,
        override val points: Int,
        override val backgroundColor: Int?,
        override val foregroundColor: Int?,
        override val answerCardState: BuffAnswerCardState,
        override val strokeColor: Color,
        override val footerBackgroundColor: Color,
        override val footerStateTextBackgroundColor: Color,
        override val footerStateTextColor: Color,
        override val footerStateText: String?,
        override val footerStateTextSubscript: String?,
        override val footerStateIconRes: Int?,
        val selectedStateStrokeColor: Color,
        val unselectedStateStrokeColor: Color,
        val liveAnswersFooterDescriptor: LiveAnswersFooterDescriptor,
        val footerValues: FooterValues?,
        val liveMode: Boolean,
        val yourPickText: String
    ) : BuffAnswerResult<BuffAnswerNotResolvedState>()

    data class Resolved(
        override val answerId: String,
        override val shouldAnimate: Boolean,
        override val isSelected: Boolean,
        override val showFooter: Boolean,
        override val imageURL: String?,
        override val text: String,
        override val answerState: BuffAnswerResolvedState,
        override val points: Int,
        override val backgroundColor: Int?,
        override val foregroundColor: Int?,
        override val answerCardState: BuffAnswerCardState,
        override val strokeColor: Color,
        override val footerBackgroundColor: Color,
        override val footerStateTextBackgroundColor: Color,
        override val footerStateTextColor: Color,
        override val footerStateText: String?,
        override val footerStateTextSubscript: String?,
        override val footerStateIconRes: Int?,
        val footerValues: FooterValues,
        var totalVotes: Int,
        val showStateTextSmall: Boolean,
        val showState: Boolean,
        val showPercentage: Boolean
    ) : BuffAnswerResult<BuffAnswerResolvedState>() {

        val percentage: Int
            get() = footerValues.percentage
    }

    internal data class LiveAnswersFooterDescriptor(
        val strokeColor: Color,
        val textColor: Color
    )

    internal data class FooterValues(
        val footerPercentageBackgroundColor: Color,
        val footerPercentageProgressColor: Gradient,
        val footerPercentageTextColor: Color,
        val percentage: Int
    )
}

internal enum class BuffAnswerNotResolvedState {
    NOT_SELECTED,
    SELECTED;
}

internal enum class BuffAnswerResolvedState {
    CORRECT,
    INCORRECT,
    NOT_SELECTED,
    VOTE;
}

internal enum class BuffAnswerCardState {
    NORMAL,
    HIGHLIGHT,
    LOWLIGHT;
}

internal data class BuffAnswerCompilerParams(
    val language: Language,
    val attributes: BaseBuffAttributes,
    val metadata: BuffMetadata,
    val engagement: VoteableEngagementResponse?,
    val vote: VoteResponse?,
)

private fun BuffAnswerNotResolvedState.getAnswerCardState(
    shouldAnimate: Boolean,
    isLiveBuff: Boolean,
): BuffAnswerCardState = when (this) {
    BuffAnswerNotResolvedState.SELECTED -> BuffAnswerCardState.HIGHLIGHT
    BuffAnswerNotResolvedState.NOT_SELECTED -> {
        if (!shouldAnimate && !isLiveBuff) {
            BuffAnswerCardState.LOWLIGHT
        } else {
            BuffAnswerCardState.NORMAL
        }
    }
}

private fun BuffAnswerResolvedState.getAnswerCardState(): BuffAnswerCardState = when (this) {
    BuffAnswerResolvedState.CORRECT -> BuffAnswerCardState.HIGHLIGHT
    BuffAnswerResolvedState.INCORRECT -> BuffAnswerCardState.NORMAL
    BuffAnswerResolvedState.VOTE -> BuffAnswerCardState.HIGHLIGHT
    BuffAnswerResolvedState.NOT_SELECTED -> BuffAnswerCardState.LOWLIGHT
}

internal fun getFooterValues(
    result: BuffAnswerResult.NotResolved,
    engagement: VoteableEngagementResponse
): BuffAnswerResult.FooterValues {
    val totalVotesCounted = engagement.votesCounted.toFloat().coerceAtLeast(1F)
    val votesCounted = engagement.perAnswer
        .find { it.answerID == result.answerId }
        ?.votesCounted ?: 0
    val footerTextColor: Color?
    val percentageProgressColor: Gradient?
    if (result.isSelected) {
        footerTextColor = result.liveAnswersFooterDescriptor.textColor
        percentageProgressColor = result.liveAnswersFooterDescriptor.strokeColor.asGradient()
    } else {
        footerTextColor = result.liveAnswersFooterDescriptor.textColor
        percentageProgressColor = result.liveAnswersFooterDescriptor.strokeColor.asGradient()
    }
    return BuffAnswerResult.FooterValues(
        footerPercentageBackgroundColor = percentageProgressColor.solid(),
        footerPercentageProgressColor = percentageProgressColor,
        footerPercentageTextColor = footerTextColor,
        percentage = (votesCounted / totalVotesCounted * 100).roundToInt()
    )
}

internal object BuffAnswerCompiler {
    @Composable
    fun assemble(
        params: BuffAnswerCompilerParams,
        data: BuffAnswerContent,
        allPointsZero: Boolean,
        allowGamePoints: Boolean
    ): BuffAnswerCompiled {
        val localisation = data.option.resolve(params.language)
        val engagement = params.engagement
        val buffStatus = params.metadata.buffStatus
        val votedAnswerID = params.vote?.answerID
        val isSelected = votedAnswerID == data.answerId
        val shouldHidePoints = (!allowGamePoints || params.metadata.buffType == BuffType.QUIZ ||
                params.metadata.buffType == BuffType.POLL ||
                (params.metadata.buffType == BuffType.POPULAR_VOTE && allPointsZero))

        val resolvedAnswerState = when (buffStatus) {
            BuffStatus.ANSWER_REPORT -> when (params.metadata.buffType) {
                BuffType.POPULAR_VOTE -> when {
                    data.isCorrect -> BuffAnswerResolvedState.CORRECT
                    isSelected && !data.isCorrect -> BuffAnswerResolvedState.INCORRECT
                    else -> BuffAnswerResolvedState.NOT_SELECTED
                }
                else -> when (data.isCorrect) {
                    true -> BuffAnswerResolvedState.CORRECT
                    else -> if (isSelected) BuffAnswerResolvedState.INCORRECT else BuffAnswerResolvedState.NOT_SELECTED
                }
            }
            BuffStatus.EXPIRED_REPORT -> if (isSelected) BuffAnswerResolvedState.VOTE
            else BuffAnswerResolvedState.NOT_SELECTED
            else -> null
        }
        val result = when {
            resolvedAnswerState != null -> {
                val totalVotesCounted = engagement?.votesCounted?.toFloat()?.coerceAtLeast(1F) ?: 1F
                val isPopularVote = params.metadata.buffType == BuffType.POPULAR_VOTE
                val strokeColor: Color?
                val footerTextColor: Color?
                val percentageProgressColor: Gradient?

                @StringRes val stateLabel: Int?
                @DrawableRes val stateIcon: Int?
                var footerStateText: String? = null
                var footerStateTextSubscript: String? = null
                when (params.metadata.buffType) {
                    BuffType.POPULAR_VOTE -> when (resolvedAnswerState) {
                        BuffAnswerResolvedState.CORRECT -> {
                            stateLabel = R.string.answer_winner
                            stateIcon = R.drawable.sportbuff_ic_correct
                            val voteColor = BuffTheme.colors.answerTile.winner.background.asGradient()
                            strokeColor = voteColor.solid()
                            footerTextColor =  BuffTheme.colors.answerTile.winner.text
                            percentageProgressColor = voteColor
                        }
                        BuffAnswerResolvedState.INCORRECT -> {
                            stateLabel = R.string.answer_yourPick
                            stateIcon = R.drawable.sportbuff_ic_incorrect
                            val voteColor = BuffTheme.colors.answerTile.wrong.background.asGradient()
                            strokeColor = voteColor.solid()
                            footerTextColor = BuffTheme.colors.answerTile.wrong.text
                            percentageProgressColor = voteColor
                        }
                        BuffAnswerResolvedState.VOTE -> {
                            stateLabel = null
                            stateIcon = null
                            val voteColor = BuffTheme.colors.answerTile.default.background.asGradient()
                            strokeColor = voteColor.solid()
                            footerTextColor = BuffTheme.colors.answerTile.default.text
                            percentageProgressColor = voteColor
                        }
                        BuffAnswerResolvedState.NOT_SELECTED -> {
                            stateLabel = null
                            stateIcon = null
                            strokeColor = null
                            footerTextColor = null
                            percentageProgressColor = null
                            footerStateText =
                                data.points.getIfNotZeroAndAllowed(allowGamePoints)?.toString()
                            footerStateTextSubscript =
                                data.points.getIfNotZeroAndAllowed(allowGamePoints)?.getPointsSuffix()
                        }
                    }
                    BuffType.PREDICTION,
                    BuffType.QUIZ,
                    BuffType.POLL,
                    BuffType.SLIDER,
                    BuffType.STAR_RATING,
                    -> when (resolvedAnswerState) {
                        BuffAnswerResolvedState.CORRECT -> {
                            stateLabel = R.string.buff_correct
                            stateIcon = R.drawable.sportbuff_ic_correct
                            strokeColor = BuffTheme.colors.answerTile.success.background
                            footerTextColor = BuffTheme.colors.answerTile.success.text
                            percentageProgressColor = strokeColor.asGradient()
                        }
                        BuffAnswerResolvedState.INCORRECT -> {
                            stateLabel = R.string.answer_yourPick
                            stateIcon = R.drawable.sportbuff_ic_incorrect
                            strokeColor = BuffTheme.colors.answerTile.wrong.background
                            footerTextColor = BuffTheme.colors.answerTile.wrong.text
                            percentageProgressColor = strokeColor.asGradient()
                        }
                        BuffAnswerResolvedState.VOTE -> {
                            stateLabel = null
                            stateIcon = null
                            strokeColor = BuffTheme.colors.answerTile.selected.background
                            footerTextColor = BuffTheme.colors.answerTile.selected.text
                            percentageProgressColor = null
                        }
                        BuffAnswerResolvedState.NOT_SELECTED -> {
                            stateLabel = null
                            stateIcon = null
                            strokeColor = null
                            footerTextColor = BuffTheme.colors.answerTile.default.text
                            percentageProgressColor = null
                            footerStateText = if (params.metadata.buffType == BuffType.PREDICTION) {
                                data.points.getIfNotZeroAndAllowed(allowGamePoints)?.toString()
                            } else {
                                null
                            }
                            footerStateTextSubscript =
                                if (params.metadata.buffType == BuffType.PREDICTION) {
                                    data.points.getIfNotZeroAndAllowed(allowGamePoints)?.getPointsSuffix()
                                } else {
                                    null
                                }
                        }
                    }
                    BuffType.STREAM_WINNER_ANNOUNCEMENT,
                    BuffType.ANNOUNCEMENT,
                    -> throw RuntimeException("Answer compilation not supported for ${params.metadata.buffType}")
                }
                val showState = buffStatus == BuffStatus.ANSWER_REPORT
                val showPercentage = buffStatus == BuffStatus.EXPIRED_REPORT ||
                        buffStatus == BuffStatus.ANSWER_REPORT
                val footerPercentageProgressColor = percentageProgressColor
                    ?: BuffTheme.colors.answerTile.percentage.background.asGradient()
                BuffAnswerResult.Resolved(
                    answerId = data.answerId,
                    shouldAnimate = true,
                    showFooter = showState || showPercentage,
                    isSelected = isSelected,
                    imageURL = localisation.imageUrl,
                    text = localisation.text,
                    answerState = resolvedAnswerState,
                    points = data.points,
                    backgroundColor = localisation.backgroundColor?.toColorIntNonEmpty(),
                    foregroundColor = localisation.textColor?.toColorIntNonEmpty(),
                    answerCardState = resolvedAnswerState.getAnswerCardState(),
                    strokeColor = strokeColor ?: BuffTheme.colors.answerTile.default.background,
                    footerBackgroundColor = strokeColor ?: BuffTheme.colors.answerTile.default.background,
                    footerStateTextBackgroundColor = strokeColor
                        ?: BuffTheme.colors.answerTile.default.background,
                    footerStateTextColor = footerTextColor ?: BuffTheme.colors.answerTile.default.text,
                    footerStateText = stateLabel?.let { id ->
                        dynamicStringResource(id = id).uppercase()
                    } ?: footerStateText,
                    footerStateTextSubscript = footerStateTextSubscript,
                    footerStateIconRes = stateIcon,
                    footerValues = BuffAnswerResult.FooterValues(
                        footerPercentageBackgroundColor = footerPercentageProgressColor.solid(),
                        footerPercentageProgressColor = footerPercentageProgressColor,
                        footerPercentageTextColor = footerTextColor
                            ?: BuffTheme.colors.answerTile.percentage.text,
                        percentage = (data.votesCounted / totalVotesCounted * 100).roundToInt()
                    ),
                    totalVotes = data.votesCounted,
                    showStateTextSmall = !isPopularVote && resolvedAnswerState != BuffAnswerResolvedState.CORRECT,
                    showState = showState,
                    showPercentage = showPercentage,
                )
            }
            else -> {
                val selectedStateStrokeColor = BuffTheme.colors.answerTile.selected.background
                val notResolvedAnswerState = if (isSelected) BuffAnswerNotResolvedState.SELECTED
                else BuffAnswerNotResolvedState.NOT_SELECTED
                BuffAnswerResult.NotResolved(
                    answerId = data.answerId,
                    shouldAnimate = true,
                    isSelected = isSelected,
                    showFooter = true,
                    imageURL = localisation.imageUrl,
                    text = localisation.text,
                    answerState = notResolvedAnswerState,
                    points = data.points,
                    backgroundColor = localisation.backgroundColor?.toColorIntNonEmpty(),
                    foregroundColor = localisation.textColor?.toColorIntNonEmpty(),
                    answerCardState = notResolvedAnswerState.getAnswerCardState(true, false),
                    strokeColor = if (isSelected) selectedStateStrokeColor
                    else BuffTheme.colors.answerTile.default.background,
                    footerBackgroundColor = BuffTheme.colors.answerTile.default.background,
                    footerStateTextBackgroundColor = BuffTheme.colors.answerTile.default.background,
                    footerStateTextColor = BuffTheme.colors.answerTile.default.text,
                    footerStateText = if (shouldHidePoints) null
                    else data.points.getIfNotZero()?.toString(),
                    footerStateTextSubscript = if (shouldHidePoints) null
                    else data.points.getIfNotZero()?.getPointsSuffix(),
                    selectedStateStrokeColor = selectedStateStrokeColor,
                    unselectedStateStrokeColor = BuffTheme.colors.answerTile.default.background,
                    footerStateIconRes = null,
                    liveAnswersFooterDescriptor = BuffAnswerResult.LiveAnswersFooterDescriptor(
                        strokeColor = BuffTheme.colors.answerTile.selected.background,
                        textColor = BuffTheme.colors.answerTile.selected.text
                    ),
                    footerValues = null,
                    liveMode = false,
                    yourPickText = dynamicStringResource(id = R.string.answer_yourPick).uppercase()
                )
            }
        }
        return BuffAnswerCompiled(
            attributes = BuffAnswerAttributes(
                isSelectable = params.vote == null,
                summaryDurationSeconds = params.attributes.summaryDurationSeconds,
                resultsDurationSeconds = params.attributes.resultsDurationSeconds,
            ),
            content = data,
            result = result,
        )
    }
}

fun Int.getIfNotZero(): Int? {
    return if (this == 0) null else this
}

fun Int.getIfNotZeroAndAllowed(allowGamePoints: Boolean): Int? {
    return if (this == 0 || !allowGamePoints) null else this
}
