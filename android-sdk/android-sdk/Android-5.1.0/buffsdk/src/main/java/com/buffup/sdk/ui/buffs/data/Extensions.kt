package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import com.buffup.sdk.R
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.BuffType
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.dynamicStringResourceOrNull
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun List<BuffAnswerCompiled>.generateHeaderBadges(
    buffStatus: BuffStatus,
    buffType: BuffType,
    allowGamePoints: Boolean
): List<Badge> {
    val findSelectedAnswer = { find { it.resultResolved?.isSelected == true } }
    val buffTypeBadge = getBuffTypeBadge(buffStatus, buffType)
    val specialBadge = getSpecialBadge(buffStatus, buffType, allowGamePoints) { findSelectedAnswer() }
    return mutableListOf<Badge>().apply {
        buffTypeBadge?.let(::add)
        specialBadge?.let(::add)
    }
}

@Composable
private fun getBuffTypeBadge(buffStatus: BuffStatus, buffType: BuffType): Badge? {
    return when (buffStatus) {
        BuffStatus.QUESTION -> {
            getBuffTypeName(buffType)?.let { getBuffTypeBadge(it) }
        }
        BuffStatus.EXPIRED_REPORT,
        BuffStatus.ANSWER_REPORT -> {
            getBuffTypeResultTitle(buffType)?.let { getBuffTypeBadge(it) }
        }
        else -> {
            null
        }
    }
}

@Composable
private fun getBuffTypeResultTitle(buffType: BuffType): String? {
    return getBuffTypeName(buffType)?.let {
        dynamicStringResource(R.string.buff_results, it)
    }
}
@Composable
private fun getBuffTypeName(buffType: BuffType): String? {
    return dynamicStringResourceOrNull(
        when (buffType) {
            BuffType.PREDICTION -> {
                R.string.buff_prediction
            }
            BuffType.QUIZ -> {
                R.string.buff_quiz
            }
            BuffType.POLL -> {
                R.string.buff_poll
            }
            BuffType.SLIDER -> {
                R.string.buff_slider
            }
            BuffType.STAR_RATING -> {
                R.string.buff_rating
            }
            BuffType.POPULAR_VOTE -> {
                R.string.buff_vote
            }
            else -> {
                null
            }
        }
    )
}

@Composable
private fun getSpecialBadge(
    buffStatus: BuffStatus,
    buffType: BuffType,
    allowGamePoints: Boolean,
    findSelectedAnswer: () -> BuffAnswerCompiled?
): Badge? {
    return when (buffType) {
        BuffType.QUIZ -> when (buffStatus) {
            BuffStatus.ANSWER_REPORT,
            BuffStatus.EXPIRED_REPORT,
            -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                when (selectedAnswer?.resultResolved?.answerState) {
                    null -> null
                    BuffAnswerResolvedState.INCORRECT -> selectedAnswerStateIncorrect()
                    else -> selectedAnswerStateCorrect(
                        points = selectedAnswer.content.points.getIfNotZeroAndAllowed(allowGamePoints)
                    )
                }
            }
            else -> {
                null
            }
        }
        BuffType.PREDICTION -> when (buffStatus) {
            BuffStatus.ANSWER_REPORT -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                when (selectedAnswer?.resultResolved?.answerState) {
                    null -> null
                    BuffAnswerResolvedState.INCORRECT -> selectedAnswerStateIncorrect()
                    else -> selectedAnswerStateCorrect(
                        points = selectedAnswer.content.points.getIfNotZeroAndAllowed(allowGamePoints)
                    )
                }
            }
            BuffStatus.EXPIRED_REPORT -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                if (selectedAnswer != null) {
                    selectedAnswerStateNeutral(points = null)
                } else {
                    null
                }
            }
            else -> {
                null
            }
        }
        BuffType.POLL -> when (buffStatus) {
            BuffStatus.EXPIRED_REPORT -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                if (selectedAnswer != null) {
                    selectedAnswerStateNeutral(points = null)
                } else {
                    null
                }
            }
            else -> {
                null
            }
        }
        BuffType.POPULAR_VOTE -> when (buffStatus) {
            BuffStatus.ANSWER_REPORT -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                if (selectedAnswer != null) {
                    selectedAnswerStateNeutral(
                        points = selectedAnswer.content.points.getIfNotZeroAndAllowed(allowGamePoints)
                    )
                } else {
                    null
                }
            }
            else -> {
                null
            }
        }
        BuffType.SLIDER,
        BuffType.STAR_RATING -> when (buffStatus) {
            BuffStatus.EXPIRED_REPORT -> {
                val selectedAnswer: BuffAnswerCompiled? = findSelectedAnswer()
                if (selectedAnswer != null) {
                    selectedAnswerStateNeutral(points = null)
                } else {
                    null
                }
            }
            else -> {
                null
            }
        }
        else -> {
            null
        }
    }
}

@Composable
private fun selectedAnswerStateNeutral(points: Int?) = Badge(
    prefix = ColoredText(
        text = points?.let { dynamicStringResource(id = R.string.buff_positiveVotePointsFormat, it) }
            ?: "",
        color = BuffTheme.colors.infoPill.semantic.success
    ),
    suffix = ColoredText(
        text = dynamicStringResource(id = R.string.buff_thanksForVoting),
        color = BuffTheme.colors.infoPill.default.text
    ),
)

@Composable
private fun selectedAnswerStateCorrect(points: Int?) = Badge(
    prefix = ColoredText(
        text = points?.let { dynamicStringResource(id = R.string.buff_positiveVotePointsFormat, it) }
            ?: "",
        color = BuffTheme.colors.infoPill.semantic.success
    ),
    suffix = ColoredText(
        text = dynamicStringResource(id = R.string.buff_niceWork),
        color = BuffTheme.colors.infoPill.default.text
    ),
)

@Composable
private fun selectedAnswerStateIncorrect() = Badge(
    prefix = ColoredText(
        text = dynamicStringResource(id = R.string.buff_incorrect),
        color = BuffTheme.colors.infoPill.semantic.error
    ),
    suffix = ColoredText(
        text = dynamicStringResource(id = R.string.buff_niceTry),
        color = BuffTheme.colors.infoPill.default.text
    ),
)

@Composable
private fun getBuffTypeBadge(title: String) = Badge(
    prefix = ColoredText(
        text = title,
        color = BuffTheme.colors.infoPill.default.text
    )
)
