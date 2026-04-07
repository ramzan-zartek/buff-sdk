package com.buffup.sdk.models.buffs

import com.buffup.sdk.data.api.models.announcement.AnnouncementLocalisationContent
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.voteable.VoteResponse
import com.buffup.sdk.data.api.models.voteable.VoteableEngagementResponse

internal abstract class BuffContent : Cloneable {
    abstract val timeToResolve: Int
    abstract val headerBadge: Badge?
    abstract val sponsor: List<Sponsor>?
    abstract val author: List<Localisation>?
    abstract val question: List<Localisation>

    @Suppress("UNCHECKED_CAST")
    fun <T : BuffContent> copy(): T {
        return clone() as T
    }
}

internal data class AnnouncementContent(
    override val timeToResolve: Int,
    override val headerBadge: Badge?,
    override val sponsor: List<Sponsor>?,
    override val author: List<Localisation>?,
    override val question: List<AnnouncementLocalisationContent>,
) : BuffContent() {
    override fun clone(): AnnouncementContent {
        return copy()
    }
}

internal data class QuestionContent(
    val engagement: VoteableEngagementResponse?,
    val vote: VoteResponse?,
    val answers: List<BuffAnswerContent>,
    val userAnswerId: String?,
    override val timeToResolve: Int,
    override val headerBadge: Badge?,
    override val sponsor: List<Sponsor>?,
    override val author: List<Localisation>?,
    override val question: List<Localisation>,
) : BuffContent() {
    override fun clone(): QuestionContent {
        return copy()
    }
}

internal data class RatingContent(
    val engagement: VoteableEngagementResponse?,
    val vote: VoteResponse?,
    val ratings: List<BuffAnswerContent>,
    override val timeToResolve: Int,
    override val headerBadge: Badge?,
    override val sponsor: List<Sponsor>?,
    override val author: List<Localisation>?,
    override val question: List<Localisation>,
) : BuffContent() {
    override fun clone(): SliderContent {
        return copy()
    }
}

internal data class SliderContent(
    val engagement: VoteableEngagementResponse?,
    val vote: VoteResponse?,
    val answers: List<BuffAnswerContent>,
    override val timeToResolve: Int,
    override val headerBadge: Badge?,
    override val sponsor: List<Sponsor>?,
    override val author: List<Localisation>?,
    override val question: List<Localisation>,
) : BuffContent() {
    override fun clone(): SliderContent {
        return copy()
    }
}

internal data class StreamWinnerContent(
    override val timeToResolve: Int,
    override val headerBadge: Badge?,
    override val sponsor: List<Sponsor>?,
    override val author: List<Localisation>?,
    override val question: List<Localisation>,
    val leaderboardId: String
) : BuffContent() {
    override fun clone(): StreamWinnerContent {
        return copy()
    }
}
