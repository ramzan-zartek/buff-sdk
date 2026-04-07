package com.buffup.sdk.data.api.models.socket

import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal open class BaseBuffSocket(
    open val eventId: String,
    open val eventName: SocketEvent,
    open val eventAt: DateTime,
)

internal data class BuffSocket<Body : SocketPayload>(
    @SerializedName(value = "id") override val eventId: String,
    @SerializedName(value = "name") override val eventName: SocketEvent,
    @SerializedName(value = "event_at") override val eventAt: DateTime,
    @SerializedName(value = "body") val body: Body,
) : BaseBuffSocket(eventId, eventName, eventAt)

internal interface SocketPayload {
    val gameId: String
    val buffId: String
    val localisations: List<Language>
}

internal data class SocketPayloadAnnouncement(
    @SerializedName(value = "gameId") override val gameId: String,
    @SerializedName(value = "announcementId") override val buffId: String,
    @SerializedName(value = "localisations") override val localisations: List<Language>,
    @SerializedName(value = "opensAt") val opensAt: String,
    @SerializedName(value = "displayDurationSeconds") val displayDurationSeconds: Long,
) : SocketPayload

internal data class SocketPayloadVoteable(
    @SerializedName(value = "gameId") override val gameId: String,
    @SerializedName(value = "voteableId") override val buffId: String,
    @SerializedName(value = "localisations") override val localisations: List<Language>,
    @SerializedName(value = "opensAt") val opensAt: String,
    @SerializedName(value = "closesAt") val closesAt: String,
    @SerializedName(value = "resolvesAt") val resolvesAt: String?,
    @SerializedName(value = "voteDurationSeconds") val voteDurationSeconds: Long,
    @SerializedName(value = "summaryDurationSeconds") val summaryDurationSeconds: Long,
    @SerializedName(value = "resultsDurationSeconds") val resultsDurationSeconds: Long,
) : SocketPayload

internal data class SocketPayloadStreamWinner(
    @SerializedName(value = "gameId") override val gameId: String,
    override val localisations: List<Language> = emptyList(),
    @SerializedName(value = "leaderboardId")
    val leaderboardId: String
) : SocketPayload {
    override val buffId: String
        get() = ""
}

internal data class ProviderUpdateSocketMessage(
    @SerializedName(value = "id") val eventId: String,
    @SerializedName(value = "name") val eventName: String,
    @SerializedName(value = "event_at") val eventAt: DateTime,
    @SerializedName(value = "body") val providerUpdateSocketPayload: ProviderUpdateSocketPayload
)

internal data class ProviderUpdateSocketPayload(
    @SerializedName(value = "streamID") val streamId: String,
    @SerializedName(value = "action") val action: String
)

internal data class LeaderboardUpdateSocketMessage(
    @SerializedName(value = "id") val id: String
)
