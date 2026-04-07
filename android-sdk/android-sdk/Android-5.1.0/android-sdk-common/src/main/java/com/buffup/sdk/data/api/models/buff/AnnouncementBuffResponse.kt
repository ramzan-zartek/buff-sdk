package com.buffup.sdk.data.api.models.buff

import com.buffup.sdk.data.api.models.announcement.AnnouncementLocalisationContentWrapper
import com.buffup.sdk.data.api.models.voteable.LocalisationTextWrapper
import com.buffup.sdk.models.buffs.SponsorWrapper
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal data class AnnouncementBuffResponse(
    @SerializedName("localisations")
    override val localisations: List<Language>,
    @SerializedName("gameId")
    override var gameId: String,
    @SerializedName("announcementId")
    override val buffId: String,
    @SerializedName("author")
    val author: LocalisationTextWrapper,
    @SerializedName("content")
    val content: AnnouncementLocalisationContentWrapper,
    @SerializedName("displayDurationSeconds")
    val displayDurationSeconds: Int,
    @SerializedName("isReplayable")
    val isReplayable: Boolean,
    @SerializedName("opensAt")
    val opensAt: DateTime?,
    @SerializedName("sponsor")
    val sponsor: SponsorWrapper?,
    @SerializedName("openedAtSeconds")
    val openedAtSeconds: Long?,
    @SerializedName("closedAtSeconds")
    val closedAtSeconds: Long?,
    @SerializedName("resolvedAtSeconds")
    val resolvedAtSeconds: Long?,
) : BuffResponse

internal data class AnnouncementBuffResponseWrapper(
    @SerializedName("announcement") val data: AnnouncementBuffResponse,
)
