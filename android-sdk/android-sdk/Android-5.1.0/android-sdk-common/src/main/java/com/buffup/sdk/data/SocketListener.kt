package com.buffup.sdk.data

import com.buffup.sdk.data.api.models.socket.SocketMessage
import com.google.gson.Gson

internal abstract class SocketListener(
    private val gson: Gson
) : SimpleSubscriptionEventListener() {

    override fun onMessageReceived(socketMessage: String, data: ByteArray) {
        message(gson.fromJson(socketMessage, SocketMessage::class.java), data)
    }

    abstract fun message(socketMessage: SocketMessage, data: ByteArray)
}
