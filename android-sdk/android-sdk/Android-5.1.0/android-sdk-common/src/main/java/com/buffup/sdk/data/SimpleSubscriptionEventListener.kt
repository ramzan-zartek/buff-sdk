package com.buffup.sdk.data

import com.buffup.sdk.ui.log.BuffLogger
import io.github.centrifugal.centrifuge.*
import java.nio.charset.StandardCharsets

internal abstract class SimpleSubscriptionEventListener : SubscriptionEventListener() {

    override fun onPublication(sub: Subscription?, event: PublicationEvent?) {
        super.onPublication(sub, event)
        event?.data ?: return
        val data = String(event.data, StandardCharsets.UTF_8)
        BuffLogger.log("Socket Message: ${sub?.channel} / $data")
        onMessageReceived(data, event.data)
    }

    override fun onJoin(sub: Subscription?, event: JoinEvent?) {
        super.onJoin(sub, event)
        BuffLogger.log("Join: ${sub?.channel} / ${event.toString()}")
    }

    override fun onLeave(sub: Subscription?, event: LeaveEvent?) {
        super.onLeave(sub, event)
        BuffLogger.log("Leave: ${sub?.channel} / ${event.toString()}")
    }

    override fun onSubscribed(sub: Subscription?, event: SubscribedEvent?) {
        super.onSubscribed(sub, event)
        BuffLogger.log("Subscribed: ${sub?.channel} / ${event.toString()}")
    }

    override fun onUnsubscribed(sub: Subscription?, event: UnsubscribedEvent?) {
        super.onUnsubscribed(sub, event)
        BuffLogger.log("Unsubscribed: ${sub?.channel} / ${event.toString()}")
    }

    override fun onSubscribing(sub: Subscription?, event: SubscribingEvent?) {
        super.onSubscribing(sub, event)
        BuffLogger.log("Subscribing: ${sub?.channel} / ${event.toString()}")
    }

    override fun onError(sub: Subscription?, event: SubscriptionErrorEvent?) {
        super.onError(sub, event)
        BuffLogger.log("Error: ${sub?.channel} / ${event?.error}")
    }

    abstract fun onMessageReceived(socketMessage: String, data: ByteArray)
}
