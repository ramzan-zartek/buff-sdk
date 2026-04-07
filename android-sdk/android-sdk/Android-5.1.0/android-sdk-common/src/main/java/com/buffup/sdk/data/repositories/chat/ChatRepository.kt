package com.buffup.sdk.data.repositories.chat

import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.data.api.services.GroupService
import com.buffup.sdk.data.store.GroupStore
import com.buffup.sdk.models.chat.MessageContent
import com.buffup.sdk.models.chat.MessageData
import com.buffup.sdk.models.chat.SenderData
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import com.pubnub.api.PubNub
import com.pubnub.api.callbacks.SubscribeCallback
import com.pubnub.api.models.consumer.PNStatus
import com.pubnub.components.chat.network.data.NetworkMessage
import com.pubnub.framework.util.flow.single
import com.pubnub.framework.util.toIsoString
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import timber.log.Timber
import java.util.*

internal interface ChatRepository {

    fun getNewMessages(channelId: String, pubNub: PubNub): Flow<MessageData>

    suspend fun fetchOldMessages(channelId: String, pubNub: PubNub): List<MessageData>

    suspend fun sendMessage(text: String, channelId: String, pubNub: PubNub)

    suspend fun refreshChatToken(): Result<String>
}

internal class ChatRepositoryImpl(
    private val analytics: Analytics,
    private val groupStore: GroupStore,
    private val groupService: GroupService,
    private val gson: Gson
) : ChatRepository {

    override fun getNewMessages(
        channelId: String,
        pubNub: PubNub
    ): Flow<MessageData> {
        var retryCount = RETRY_COUNT
        return callbackFlow {
            val callback: SubscribeCallback = object : SubscribeCallback() {
                override fun status(pubnub: PubNub, pnStatus: PNStatus) {
                    BuffLogger.log("Chat status ${pnStatus.statusCode}")
                    if (pnStatus.statusCode == 403 && --retryCount != 0) {
                        pnStatus.retry()
                    } else {
                        retryCount = RETRY_COUNT
                    }
                }

                override fun message(pubnub: PubNub, pnMessageResult: NetworkMessage) {
                    BuffLogger.log("Chat: Message received: $pnMessageResult")
                    try {
                        val message =
                            gson.fromJson(pnMessageResult.message, MessageContent::class.java)
                        pnMessageResult.timetoken?.let {
                            trySendBlocking(MessageData(it, message))
                        }
                    } catch (e: Exception) {
                        BuffLogger.log("Chat: Error while parsing json ${e.stackTrace}")
                    }
                }
            }
            pubNub.addListener(callback)
            awaitClose { pubNub.removeListener(callback) }
        }
    }

    override suspend fun fetchOldMessages(
        channelId: String,
        pubNub: PubNub
    ): List<MessageData> {
        try {
            val result = pubNub
                .fetchMessages(
                    channels = listOf(channelId),
                    includeMessageActions = false,
                    includeUUID = true,
                )
                .single()
            result.channels.iterator().forEach { (channel, messages) ->
                val newMessages = mutableListOf<MessageData>()
                messages.onEach {
                    try {
                        val message = gson.fromJson(it.message, MessageContent::class.java)
                        newMessages.add(MessageData(it.timetoken, message))
                    } catch (e: Exception) {
                        Timber.d("Error while parsing json", e.stackTrace)
                    }
                }
                return newMessages
            }
            return emptyList()
        } catch (e: Exception) {
            Timber.d("Error while fetching old messages", e.stackTrace)
            return emptyList()
        }
    }

    override suspend fun refreshChatToken(): Result<String> {
        return kotlin.runCatching {
            groupService.exchangeChatToken().token
        }
    }

    override suspend fun sendMessage(text: String, channelId: String, pubNub: PubNub) {
        BuffLogger.log("Sending message: $text $pubNub")
        analytics.add(Analytics.CHAT_MESSAGE_SEND)
        pubNub.publish(
            channelId,
            MessageContent(
                id = UUID.randomUUID().toString(),
                text = text,
                sender = SenderData(
                    name = groupStore.accountRepository.getUser().value.account?.displayName
                        ?: UNKNOWN,
                    id = groupStore.getUserId(),
                    profileUrl = groupStore.accountRepository.getUser().value.account?.avatarURL ?: ""
                ),
                createdAt = System.currentTimeMillis().toIsoString(),
                type = DEFAULT
            ),
            shouldStore = true,
            usePost = true
        ).single(
            onComplete = {
                BuffLogger.log("Chat Message was sent successfully: $text")
            },
            onError = { e ->
                BuffLogger.log("Chat Error while sending message: $text  ${e.stackTrace}")
            }
        )
    }

    companion object {
        private const val DEFAULT = "default"
        private const val UNKNOWN = "Unknown"
        private const val RETRY_COUNT = 3
    }
}
