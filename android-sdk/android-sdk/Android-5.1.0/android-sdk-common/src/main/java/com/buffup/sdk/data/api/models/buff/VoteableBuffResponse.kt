package com.buffup.sdk.data.api.models.buff

import com.buffup.sdk.data.api.models.voteable.*
import com.buffup.sdk.data.api.models.voteable.AnswerInterface
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.Lifecycle
import com.buffup.sdk.data.api.models.voteable.LocalisationTextWrapper
import com.buffup.sdk.data.api.models.voteable.VoteableAnswer
import com.buffup.sdk.models.buffs.SponsorWrapper
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal data class VoteableBuffResponse(
    @SerializedName("localisations")
    override val localisations: List<Language>,
    @SerializedName("gameId")
    override var gameId: String,
    @SerializedName("voteableId", alternate = ["id"])
    override val buffId: String,
    @SerializedName("answerInterface")
    val answerInterface: AnswerInterface,
    @SerializedName("answers")
    val answers: List<VoteableAnswer>,
    @SerializedName("author")
    val author: LocalisationTextWrapper,
    @SerializedName("closesAt")
    val closesAt: DateTime?,
    @SerializedName("voteDurationSeconds")
    val voteDurationSeconds: Int,
    @SerializedName("summaryDurationSeconds")
    val summaryDurationSeconds: Int,
    @SerializedName("resultsDurationSeconds")
    val resultsDurationSeconds: Int,
    @SerializedName("isReplayable")
    val isReplayable: Boolean,
    @SerializedName("layout")
    val layout: Layout,
    @SerializedName("lifecycle")
    val lifecycle: Lifecycle,
    @SerializedName("opensAt")
    val opensAt: DateTime?,
    @SerializedName("participationPoints")
    val participationPoints: Int?,
    @SerializedName("question")
    val question: LocalisationTextWrapper,
    @SerializedName("resolvesAt")
    val resolvesAt: DateTime?,
    @SerializedName("sponsor")
    val sponsor: SponsorWrapper?,
    @SerializedName("openedAtSeconds")
    val openedAtSeconds: Long?,
    @SerializedName("closedAtSeconds")
    val closedAtSeconds: Long?,
    @SerializedName("resolvedAtSeconds")
    val resolvedAtSeconds: Long?,
) : BuffResponse

internal data class VoteableBuffResponseWrapper(
    @SerializedName("voteable") val data: VoteableBuffResponse,
)
