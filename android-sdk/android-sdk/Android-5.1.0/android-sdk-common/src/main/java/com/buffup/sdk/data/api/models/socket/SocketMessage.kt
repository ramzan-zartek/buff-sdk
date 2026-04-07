package com.buffup.sdk.data.api.models.socket

internal sealed class SocketMessage {
    data class Announcement(val buff: BuffSocket<SocketPayloadAnnouncement>) : SocketMessage()
    data class Voteable(val buff: BuffSocket<SocketPayloadVoteable>) : SocketMessage()
    data class StreamWinner(val pubNub: BuffSocket<SocketPayloadStreamWinner>) : SocketMessage()
    data class StreamConfig(val config: BaseBuffSocket) : SocketMessage()
    object GroupUpdate : SocketMessage()
    object Reaction : SocketMessage()
    object Unknown : SocketMessage()
}
