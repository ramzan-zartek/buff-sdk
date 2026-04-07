package com.buffup.sdk.data.api.models.buff

import com.buffup.sdk.data.api.models.stream.Pagination
import com.buffup.sdk.data.api.models.voteable.VoteResponse
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.BuffVod
import com.google.gson.annotations.SerializedName
import kotlin.math.abs

internal data class BuffVodListResponse(
    @SerializedName("vods") val vodData: List<VodDataResponse>,
    @SerializedName("pagination") val pagination: Pagination?,
)

internal data class BuffVodVoteablesListResponse(
    @SerializedName("voteables") val voteables: List<VoteableBuffResponse>,
    @SerializedName("vod") val vodData: VodDataResponse?,
)

internal data class BuffVodAnnouncementsListResponse(
    @SerializedName("announcements") val announcements: List<AnnouncementBuffResponse>,
    @SerializedName("vod") val vodData: VodDataResponse?,
)

internal fun BuffResponse.generateVodBuffs(
    vote: VoteResponse?,
): List<BuffVod> = when (this) {
    is AnnouncementBuffResponse -> announcementVodBuffs(vote)
    is VoteableBuffResponse -> voteableVodBuffs(vote)
}

private fun AnnouncementBuffResponse.announcementVodBuffs(
    vote: VoteResponse?,
): List<BuffVod> {
    val list = mutableListOf<BuffVod>()
    if (this.openedAtSeconds != null) {
        list.add(
            BuffVod(
                votableId = buffId,
                time = openedAtSeconds,
                status = BuffStatus.QUESTION,
                language = localisations,
                vote = vote,
            )
        )
    }
    return list
}

private fun VoteableBuffResponse.voteableVodBuffs(
    vote: VoteResponse?,
): List<BuffVod> {
    val list = mutableListOf<BuffVod>()
    if (this.openedAtSeconds != null) {
        list.add(
            BuffVod(
                votableId = buffId,
                time = openedAtSeconds,
                status = BuffStatus.QUESTION,
                language = localisations,
                vote = vote,
            )
        )
    }
    if (this.resolvedAtSeconds != null) {
        list.add(
            BuffVod(
                votableId = buffId,
                time = resolvedAtSeconds,
                status = BuffStatus.ANSWER_REPORT,
                language = localisations,
                vote = vote,
            )
        )
    }
    if (this.closedAtSeconds != null) {
        val resolvesAtOffset = this.resolvedAtSeconds

        val areResolvedAndClosedNotOnSameTime = resolvesAtOffset === null ||
                abs(resolvesAtOffset - closedAtSeconds) > 1

        if (areResolvedAndClosedNotOnSameTime) {
            list.add(
                BuffVod(
                    votableId = buffId,
                    time = closedAtSeconds,
                    status = BuffStatus.EXPIRED_REPORT,
                    language = localisations,
                    vote = vote,
                )
            )
        }
    }

    return list
}
