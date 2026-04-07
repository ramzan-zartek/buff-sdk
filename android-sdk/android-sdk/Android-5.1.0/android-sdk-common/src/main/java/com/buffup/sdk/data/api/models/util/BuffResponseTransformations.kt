package com.buffup.sdk.data.api.models.util

import com.buffup.sdk.common.Constants.DEFAULT_ANNOUNCEMENT_TIME
import com.buffup.sdk.common.Constants.UNKNOWN_PRIORITY
import com.buffup.sdk.data.api.models.buff.AnnouncementBuffResponse
import com.buffup.sdk.data.api.models.buff.BuffResponse
import com.buffup.sdk.data.api.models.buff.VoteableBuffResponse
import com.buffup.sdk.data.api.models.config.WelcomeBuff
import com.buffup.sdk.data.api.models.config.WelcomeBuffAnswer
import com.buffup.sdk.data.api.models.socket.BuffSocket
import com.buffup.sdk.data.api.models.socket.SocketPayloadStreamWinner
import com.buffup.sdk.data.api.models.voteable.*
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.ui.buffs.data.*
import java.util.*

internal fun BuffResponse.transform(
    buffStatus: BuffStatus? = null,
    engagement: VoteableEngagementResponse? = null,
    vote: VoteResponse? = null,
    isVod: Boolean = false,
): AnyBuffCompiled? = when (this) {
    is AnnouncementBuffResponse -> this.transformAnnouncement(
        isVod = isVod,
    )
    is VoteableBuffResponse -> this.transformVoteable(
        voteableStatus = buffStatus,
        engagement = engagement,
        vote = vote,
        isVod = isVod,
    )
}

internal fun BuffSocket<SocketPayloadStreamWinner>.transform(): StreamWinnerBuffCompiled {
    return StreamWinnerBuffCompiled(
        attributes = DefaultBuffAttributes(
            displayDurationSeconds = DEFAULT_ANNOUNCEMENT_TIME,
            voteDurationSeconds = DEFAULT_ANNOUNCEMENT_TIME,
            summaryDurationSeconds = DEFAULT_ANNOUNCEMENT_TIME,
            resultsDurationSeconds = DEFAULT_ANNOUNCEMENT_TIME,
            closesAt = null,
            opensAt = eventAt,
            participationPoints = null,
            resolvesAt = null,
            showCloseButton = true,
            showTimer = true,
            openedAtSeconds = null,
            closedAtSeconds = null,
            resolvedAtSeconds = null,
            layout = Layout.HORIZONTAL
        ),
        metadata = BuffMetadata(
            gameId = this.body.gameId,
            buffId = this.body.buffId,
            buffStatus = BuffStatus.STREAM_WINNER_ANNOUNCEMENT,
            buffType = BuffType.STREAM_WINNER_ANNOUNCEMENT,
            priority = UNKNOWN_PRIORITY,
            isVod = false,
        ),
        data = StreamWinnerContent(
            sponsor = emptyList(),
            author = emptyList(),
            timeToResolve = 15,
            headerBadge = null,
            question = emptyList(),
            leaderboardId = this.body.leaderboardId
        ),
    )
}

private fun AnnouncementBuffResponse.transformAnnouncement(
    isVod: Boolean,
) = buildAnnouncementBuff(
    isVod = isVod,
)

private fun VoteableBuffResponse.transformVoteable(
    voteableStatus: BuffStatus?,
    engagement: VoteableEngagementResponse?,
    vote: VoteResponse?,
    isVod: Boolean,
): AnyBuffCompiled? {
    val buffStatus = voteableStatus ?: return null
    val getQuestionBuff = { buffType: BuffType ->
        buildQuestionBuff(
            buffStatus = buffStatus,
            buffType = buffType,
            engagement = engagement,
            vote = vote,
            isVod = isVod
        )
    }
    return when (lifecycle) {
        Lifecycle.POLL -> when (answerInterface) {
            AnswerInterface.DISCRETE_SLIDER -> {
                buildSliderBuff(
                    buffStatus = buffStatus,
                    engagement = engagement,
                    vote = vote,
                    isVod = isVod,
                )
            }
            AnswerInterface.PICK_ONE -> getQuestionBuff(BuffType.POLL)
            AnswerInterface.STAR_SELECT -> {
                buildRatingBuff(
                    buffStatus = buffStatus,
                    engagement = engagement,
                    vote = vote,
                    isVod = isVod
                )
            }
            AnswerInterface.UNSPECIFIED -> null
        }
        Lifecycle.POPULAR_VOTE -> when (buffStatus) {
            BuffStatus.QUESTION, BuffStatus.ANSWER_REPORT -> getQuestionBuff(BuffType.POPULAR_VOTE)
            else -> null
        }
        Lifecycle.PREDICTION -> getQuestionBuff(BuffType.PREDICTION)
        Lifecycle.QUIZ -> getQuestionBuff(BuffType.QUIZ)
        Lifecycle.UNSPECIFIED -> null
    }
}

private fun AnnouncementBuffResponse.buildAnnouncementBuff(
    isVod: Boolean,
) = AnnouncementBuffCompiled(
    attributes = DefaultBuffAttributes(
        displayDurationSeconds = displayDurationSeconds,
        voteDurationSeconds = displayDurationSeconds,
        summaryDurationSeconds = displayDurationSeconds,
        resultsDurationSeconds = displayDurationSeconds,
        closesAt = null,
        opensAt = opensAt,
        participationPoints = null,
        resolvesAt = null,
        showCloseButton = true,
        showTimer = true,
        openedAtSeconds = openedAtSeconds,
        closedAtSeconds = null,
        resolvedAtSeconds = null,
        layout = Layout.HORIZONTAL
    ),
    metadata = BuffMetadata(
        gameId = gameId,
        buffId = buffId,
        buffStatus = BuffStatus.ANNOUNCEMENT,
        buffType = BuffType.ANNOUNCEMENT,
        priority = UNKNOWN_PRIORITY,
        isVod = isVod,
    ),
    data = AnnouncementContent(
        timeToResolve = displayDurationSeconds,
        headerBadge = null,
        sponsor = sponsor?.localisations,
        author = author.localisations,
        question = content.localisations,
    ),
)

private fun VoteableBuffResponse.buildQuestionBuff(
    buffStatus: BuffStatus,
    buffType: BuffType,
    engagement: VoteableEngagementResponse?,
    vote: VoteResponse?,
    isVod: Boolean,
): QuestionBuffCompiled {
    return QuestionBuffCompiled(
        attributes = DefaultBuffAttributes(
            displayDurationSeconds = voteDurationSeconds,
            voteDurationSeconds = voteDurationSeconds,
            summaryDurationSeconds = summaryDurationSeconds,
            resultsDurationSeconds = resultsDurationSeconds,
            closesAt = closesAt,
            opensAt = opensAt,
            participationPoints = participationPoints,
            resolvesAt = resolvesAt,
            showCloseButton = true,
            showTimer = buffStatus == BuffStatus.QUESTION,
            openedAtSeconds = openedAtSeconds,
            closedAtSeconds = closedAtSeconds,
            resolvedAtSeconds = resolvedAtSeconds,
            layout = layout
        ),
        metadata = BuffMetadata(
            gameId = gameId,
            buffId = buffId,
            buffStatus = buffStatus,
            buffType = buffType,
            priority = UNKNOWN_PRIORITY,
            isVod = isVod,
        ),
        data = QuestionContent(
            engagement = engagement,
            vote = vote,
            answers = answers.map { answer -> answer.transform(engagement = engagement) },
            userAnswerId = vote?.answerID,
            sponsor = sponsor?.localisations,
            author = author.localisations,
            timeToResolve = when (buffStatus) {
                BuffStatus.EXPIRED_REPORT -> summaryDurationSeconds
                BuffStatus.ANSWER_REPORT -> summaryDurationSeconds + resultsDurationSeconds
                else -> voteDurationSeconds
            },
            headerBadge = null,
            question = question.localisations,
        ),
    )
}

private fun VoteableBuffResponse.buildRatingBuff(
    buffStatus: BuffStatus,
    engagement: VoteableEngagementResponse?,
    vote: VoteResponse?,
    isVod: Boolean,
): RatingBuffCompiled {
    return RatingBuffCompiled(
        attributes = DefaultBuffAttributes(
            displayDurationSeconds = voteDurationSeconds,
            voteDurationSeconds = voteDurationSeconds,
            summaryDurationSeconds = summaryDurationSeconds,
            resultsDurationSeconds = resultsDurationSeconds,
            closesAt = closesAt,
            opensAt = opensAt,
            participationPoints = participationPoints,
            resolvesAt = resolvesAt,
            showCloseButton = true,
            showTimer = buffStatus == BuffStatus.QUESTION,
            openedAtSeconds = openedAtSeconds,
            closedAtSeconds = closedAtSeconds,
            resolvedAtSeconds = resolvedAtSeconds,
            layout = layout
        ),
        metadata = BuffMetadata(
            gameId = gameId,
            buffId = buffId,
            buffStatus = buffStatus,
            buffType = BuffType.STAR_RATING,
            priority = UNKNOWN_PRIORITY,
            isVod = isVod,
        ),
        data = RatingContent(
            engagement = engagement,
            vote = vote,
            ratings = answers.map { answer -> answer.transform(engagement = engagement) },
            sponsor = sponsor?.localisations,
            author = author.localisations,
            timeToResolve = when (buffStatus) {
                BuffStatus.EXPIRED_REPORT -> summaryDurationSeconds
                BuffStatus.ANSWER_REPORT -> summaryDurationSeconds + resultsDurationSeconds
                else -> voteDurationSeconds
            },
            headerBadge = null,
            question = question.localisations,
        ),
    )
}

private fun VoteableBuffResponse.buildSliderBuff(
    buffStatus: BuffStatus,
    engagement: VoteableEngagementResponse?,
    vote: VoteResponse?,
    isVod: Boolean,
) = SliderBuffCompiled(
    attributes = DefaultBuffAttributes(
        displayDurationSeconds = voteDurationSeconds,
        voteDurationSeconds = voteDurationSeconds,
        summaryDurationSeconds = summaryDurationSeconds,
        resultsDurationSeconds = resultsDurationSeconds,
        closesAt = closesAt,
        opensAt = opensAt,
        participationPoints = participationPoints,
        resolvesAt = resolvesAt,
        showCloseButton = true,
        showTimer = buffStatus == BuffStatus.QUESTION,
        openedAtSeconds = openedAtSeconds,
        closedAtSeconds = closedAtSeconds,
        resolvedAtSeconds = resolvedAtSeconds,
        layout = layout
    ),
    metadata = BuffMetadata(
        gameId = gameId,
        buffId = buffId,
        buffStatus = buffStatus,
        buffType = BuffType.SLIDER,
        priority = UNKNOWN_PRIORITY,
        isVod = isVod,
    ),
    data = SliderContent(
        engagement = engagement,
        vote = vote,
        answers = answers.map { answer -> answer.transform(engagement = engagement) },
        sponsor = sponsor?.localisations,
        author = author.localisations,
        timeToResolve = when (buffStatus) {
            BuffStatus.EXPIRED_REPORT -> summaryDurationSeconds
            BuffStatus.ANSWER_REPORT -> summaryDurationSeconds + resultsDurationSeconds
            else -> voteDurationSeconds
        },
        headerBadge = null,
        question = question.localisations,
    ),
)

internal fun WelcomeBuff.transform(
    gameId: String,
) = QuestionBuffCompiled(
    attributes = DefaultBuffAttributes(
        displayDurationSeconds = displayDurationSeconds,
        voteDurationSeconds = displayDurationSeconds,
        summaryDurationSeconds = displayDurationSeconds,
        resultsDurationSeconds = displayDurationSeconds,
        closesAt = null,
        participationPoints = null,
        opensAt = null,
        resolvesAt = null,
        showCloseButton = true,
        showTimer = true,
        openedAtSeconds = null,
        closedAtSeconds = null,
        resolvedAtSeconds = null,
        layout = Layout.HORIZONTAL
    ),
    metadata = BuffMetadata(
        gameId = gameId,
        buffId = welcomeBuffId,
        buffStatus = BuffStatus.QUESTION,
        buffType = BuffType.QUIZ,
        priority = UNKNOWN_PRIORITY,
        isVod = false,
        isWelcomeBuff = true
    ),
    data = QuestionContent(
        engagement = null,
        vote = null,
        answers = answers.map { answer -> answer.transform(engagement = null) },
        userAnswerId = null,
        sponsor = emptyList(),
        author = author.localisations,
        timeToResolve = displayDurationSeconds,
        headerBadge = null,
        question = question.localisations,
    ),
)

private fun VoteableAnswer.transform(engagement: VoteableEngagementResponse?): BuffAnswerContent {
    val answerEngagement = engagement?.perAnswer?.find { it.answerID == id }
    return BuffAnswerContent(
        answerId = id,
        option = localisations,
        points = points,
        isCorrect = correct,
        votesCounted = answerEngagement?.votesCounted ?: 0,
        backgroundColor = null,
        foregroundColor = null,
    )
}

private fun WelcomeBuffAnswer.transform(engagement: VoteableEngagementResponse?): BuffAnswerContent {
    val answerEngagement = engagement?.perAnswer?.find { it.answerID == id }
    return BuffAnswerContent(
        answerId = id ?: UUID.randomUUID().toString(),
        option = localisations,
        points = points,
        isCorrect = correct,
        votesCounted = answerEngagement?.votesCounted ?: 0,
        backgroundColor = null,
        foregroundColor = null,
    )
}
