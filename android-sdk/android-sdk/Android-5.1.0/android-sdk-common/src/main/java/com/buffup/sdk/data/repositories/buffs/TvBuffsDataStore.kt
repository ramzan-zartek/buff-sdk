package com.buffup.sdk.data.repositories.buffs

import com.buffup.sdk.data.api.models.socket.SocketEvent
import com.buffup.sdk.data.api.models.socket.SocketMessage
import com.buffup.sdk.data.api.models.util.asSocketEvent
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled

internal interface TvBuffsDataStore {

    fun storeMessage(message: SocketMessage, data: ByteArray)
    fun getMessage(buffCompiled: AnyBuffCompiled): ByteArray?
}

internal class TvBuffsDataStoreImpl : TvBuffsDataStore {

    var map = hashMapOf<String, ByteArray>()

    override fun storeMessage(message: SocketMessage, data: ByteArray) {
        when (message) {
            is SocketMessage.Announcement -> {
                map[generateStoredBuffKey(message.buff.body.buffId, message.buff.eventName)] =
                    data
            }
            is SocketMessage.Voteable -> {
                map[generateStoredBuffKey(message.buff.body.buffId, message.buff.eventName)] =
                    data
            }
            is SocketMessage.StreamWinner -> {
                map[generateStoredBuffKey(message.pubNub.body.buffId, message.pubNub.eventName)] =
                    data
            }
            else -> {}
        }
    }

    override fun getMessage(buffCompiled: AnyBuffCompiled): ByteArray? {
        val key = generateStoredBuffKey(
            buffCompiled.metadata.buffId,
            buffCompiled.metadata.buffStatus.asSocketEvent
        )
        return map.remove(key)
    }

    private fun generateStoredBuffKey(buffId: String, socketEvent: SocketEvent): String {
        return "$buffId-$socketEvent"
    }
}
