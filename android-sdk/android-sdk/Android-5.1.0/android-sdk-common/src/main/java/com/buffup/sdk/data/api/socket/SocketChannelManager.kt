package com.buffup.sdk.data.api.socket

import com.buffup.sdk.ui.log.BuffLogger
import io.github.centrifugal.centrifuge.Client
import io.github.centrifugal.centrifuge.DuplicateSubscriptionException
import io.github.centrifugal.centrifuge.Subscription
import io.github.centrifugal.centrifuge.SubscriptionEventListener
import timber.log.Timber

internal interface ChannelManager {
    fun subscribe(subListener: SubscriptionEventListener)
    fun subscribeChannel(channel: String, subListener: SubscriptionEventListener)
    fun addChannelSubscription(channel: String, subListener: SubscriptionEventListener)
    fun removeChannelSubscription(channel: String)
    fun sendMessageToChannel(channel: String, message: ByteArray)
    fun removeAllSubscriptions()
    fun pause()
    fun resume()
}

internal class SocketChannelManager(
    val client: Client,
    private val defaultChannels: List<String>
) : ChannelManager {

    private val subscribedChannels: ArrayList<Subscription> = arrayListOf()

    private val channels: ArrayList<String> = arrayListOf<String>().apply {
        addAll(defaultChannels)
    }

    override fun subscribe(subListener: SubscriptionEventListener) {
        channels.iterator().forEach {
            addChannelSubscription(it, subListener)
        }
    }

    override fun subscribeChannel(channel: String, subListener: SubscriptionEventListener) {
        val sub: Subscription = try {
            client.newSubscription(channel, subListener)
        } catch (e: Exception) {
            BuffLogger.log(e.stackTraceToString())
            return
        }
        sub.subscribe()
        subscribedChannels.add(sub)
    }

    override fun addChannelSubscription(channel: String, subListener: SubscriptionEventListener) {
        if (subscribedChannels.find { it.channel == channel } == null) {
            subscribeChannel(channel, subListener)
        }
    }

    override fun removeChannelSubscription(channel: String) {
        val sub = subscribedChannels.find { it.channel == channel }
        if (sub != null) {
            try {
                client.removeSubscription(sub)
            } catch (e: DuplicateSubscriptionException) {
                Timber.e(e)
                return
            }
            subscribedChannels.remove(sub)
        }
    }

    override fun sendMessageToChannel(channel: String, message: ByteArray) {
        client.publish(channel, message, null)
    }

    override fun removeAllSubscriptions() {
        clearSubscriptions()
    }

    override fun pause() {
        client.disconnect()
    }

    override fun resume() {
        client.connect()
    }

    private fun clearSubscriptions() {
        subscribedChannels.forEach {
            try {
                client.removeSubscription(it)
            } catch (e: DuplicateSubscriptionException) {
                Timber.e(e)
                return
            }
        }
        subscribedChannels.clear()
    }
}
