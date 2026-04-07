package com.buffup.sdk.data.managers

import com.buffup.sdk.data.api.models.globalchat.BannedUserDataDto
import com.buffup.sdk.data.api.models.globalchat.ChatMessageAuthorDto
import com.buffup.sdk.data.api.models.globalchat.ChatMessageDto
import com.buffup.sdk.data.api.models.globalchat.PinnedMessageDto
import com.buffup.sdk.domain.model.globalchat.ChatMessage
import com.buffup.sdk.domain.model.globalchat.ChatMessageAuthor
import com.buffup.sdk.domain.model.globalchat.PinnedMessage
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import com.google.gson.internal.LinkedTreeMap
import com.pubnub.api.PNConfiguration
import com.pubnub.api.PubNub
import com.pubnub.api.PubNubError
import com.pubnub.api.PubNubException
import com.pubnub.api.UserId
import com.pubnub.api.callbacks.SubscribeCallback
import com.pubnub.api.enums.PNLogVerbosity
import com.pubnub.api.models.consumer.PNBoundedPage
import com.pubnub.api.models.consumer.PNStatus
import com.pubnub.api.models.consumer.pubsub.PNMessageResult
import com.pubnub.api.models.consumer.pubsub.PNPresenceEventResult
import com.pubnub.api.models.consumer.pubsub.PNSignalResult
import com.pubnub.api.models.consumer.pubsub.files.PNFileEventResult
import com.pubnub.api.models.consumer.pubsub.message_actions.PNMessageActionResult
import com.pubnub.api.models.consumer.pubsub.objects.PNObjectEventResult
import com.pubnub.api.models.consumer.pubsub.objects.PNSetChannelMetadataEventMessage
import com.pubnub.framework.util.flow.single
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

internal interface PubnubChatManager {

    var onRefreshToken: (() -> Unit)?

    val messages: StateFlow<List<ChatMessage>>
    val pinnedMessage: StateFlow<PinnedMessage>

    suspend fun initialize(
        userId: String,
        displayName: String?,
        email: String?,
        profileImageUrl: String?,
        token: String
    )

    suspend fun fetchOldMessages()

    suspend fun sendMessage(text: String)

    suspend fun setChannelData(
        channel: String,
        pubKey: String,
        subKey: String
    )

    fun setToken(token: String)

    fun isUserBanned(): Boolean

    fun release()
}

internal class PubnubChatManagerImpl(
    private val gson: Gson
) : PubnubChatManager {

    override var onRefreshToken: (() -> Unit)? = null

    private val _messages: MutableStateFlow<List<ChatMessage>> = MutableStateFlow(emptyList())
    override val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _pinnedMessage: MutableStateFlow<PinnedMessage> = MutableStateFlow(PinnedMessage(null))
    override val pinnedMessage: StateFlow<PinnedMessage> = _pinnedMessage.asStateFlow()

    private var pubNub: PubNub? = null
    private var channels = emptyList<String>()
    private val channelsToSubscribe: List<String>
        get() = if (channels.isEmpty()) emptyList() else (channels + "chat-moderation")

    private var subKey: String? = null
    private var pubKey: String? = null

    private var lastTimeToken: Long? = null
    private var canFetchMessages: Boolean = true
    private var accessToken: String? = null
    private var userId: String? = null

    private var parentJob: Job? = null
    private var scope: CoroutineScope? = null

    private val pubNubListener by lazy {
        object : SubscribeCallback() {
            override fun status(pubnub: PubNub, pnStatus: PNStatus) {
                log("status: $pnStatus")
                if (pnStatus.statusCode == 403) {
                    onRefreshToken?.invoke()
                }
            }

            override fun message(pubnub: PubNub, pnMessageResult: PNMessageResult) {
                log("message: ${pnMessageResult.message} ${pnMessageResult.timetoken}")
                try {
                    val message = gson.fromJson(pnMessageResult.message, ChatMessageDto::class.java)
                    if (message.type == DEFAULT) {
                        val updatedMessages = listOf(message.toDomainModel(pnMessageResult.timetoken)) + _messages.value
                        scope?.launch {
                            _messages.emit(updatedMessages)
                        }
                    } else if (message.type == "system" && message.action in listOf("ban", "unban") && message.data != null) {
                        val userData = gson.fromJson(message.data, BannedUserDataDto::class.java)
                        if (userData.id == userId) {
                            onRefreshToken?.invoke()
                        }
                    }
                } catch (e: Exception) {
                    log("message: Error while parsing json ${e.stackTrace}")
                }
            }

            override fun presence(pubnub: PubNub, pnPresenceEventResult: PNPresenceEventResult) {
                log("presence: ${pnPresenceEventResult.event}")
            }

            override fun objects(pubnub: PubNub, objectEvent: PNObjectEventResult) {
                if (objectEvent.extractedMessage is PNSetChannelMetadataEventMessage) {
                    log("objects: ${objectEvent.extractedMessage}")
                    val metadata = (objectEvent.extractedMessage as PNSetChannelMetadataEventMessage).data
                    scope?.launch {
                        try { val pinnedMessage = metadata.custom as LinkedTreeMap<*, *>
                            val pinnedMessageTimetoken = (pinnedMessage.getOrDefault("pinnedMessageTimetoken", null) as? String)?.toLong()
                            pinnedMessageTimetoken?.let {
                                _pinnedMessage.emit(PinnedMessage(getMessageByToken(it)))
                            } ?: clearPinnedMessage()
                        } catch (e: Exception) {
                            clearPinnedMessage()
                            log("objects: ${e.stackTraceToString()}")
                        }
                    }
                }
            }

            override fun file(pubnub: PubNub, pnFileEventResult: PNFileEventResult) {
                log("file ${pnFileEventResult}")
                super.file(pubnub, pnFileEventResult)
            }

            override fun messageAction(pubnub: PubNub, pnMessageActionResult: PNMessageActionResult) {
                log("messageAction ${pnMessageActionResult.data.type}")
                super.messageAction(pubnub, pnMessageActionResult)
                if (pnMessageActionResult.data.type == "deleted") {
                    val deletedTimeToken = pnMessageActionResult.data.messageTimetoken
                    val deletedMessage = _messages.value.firstOrNull { it.timeToken == deletedTimeToken }
                    if (deletedMessage != null) {
                        val updatedMessages = _messages.value - deletedMessage
                        scope?.launch {
                            _messages.emit(updatedMessages)
                        }
                    }
                }
            }

            override fun signal(pubnub: PubNub, pnSignalResult: PNSignalResult) {
                log("signal ${pnSignalResult}")
                super.signal(pubnub, pnSignalResult)
            }
        }
    }

    override suspend fun initialize(
        userId: String,
        displayName: String?,
        email: String?,
        profileImageUrl: String?,
        token: String
    ) {
        log("initializing PubNub token=$token")
        parentJob = SupervisorJob()
        scope = CoroutineScope(Dispatchers.IO + parentJob!!)
        this.userId = userId
        pubNub = PubNub(
            PNConfiguration(
                userId = UserId(userId)
            ).apply {
                this.subscribeKey = subKey ?: ""
                this.publishKey = pubKey ?: ""
                logVerbosity = PNLogVerbosity.BODY
            }
        ).apply {
            setUUIDMetadata(
                uuid = userId,
                name = displayName,
                email = email,
                custom = mapOf(Pair("nickname", displayName)),
                profileUrl = profileImageUrl,
                includeCustom = true,
            ).async { _, _ -> }
            setToken(token)
            accessToken = token
        }
        pubNub?.addListener(pubNubListener)
        pubNub?.subscribe(channelsToSubscribe)
        fetchOldMessages()
        fetchPinnedMessage()
    }

    private suspend fun fetchPinnedMessage() {
        log("Fetching pinned message")
        getPinnedMessageData()?.let {
            it.pinnedMessageTimetoken?.let { token ->
                val pinnedMessage = PinnedMessage(getMessageByToken(token))
                _pinnedMessage.emit(pinnedMessage)
                log("Pinned message: $pinnedMessage")
            }
        }
    }

    private suspend fun getPinnedMessageData(): PinnedMessageDto? = suspendCoroutine { continuation ->
        pubNub?.getChannelMetadata(channels.first(), true)?.async { result, status ->
            if (!status.error) {
                log("Channel meta data: ${result?.data?.toString()}")
                result?.data?.let {
                    try {
                        val pinnedMessage = it.custom as LinkedTreeMap<*, *>
                        val pinnedMessageTimetoken = (pinnedMessage.getOrDefault("pinnedMessageTimetoken", null) as? String)?.toLong()
                        continuation.resume(PinnedMessageDto(pinnedMessageTimetoken))
                    } catch (ignored: Exception) {
                        continuation.resume(null)
                    }
                } ?: continuation.resume(null)
            } else {
                continuation.resume(null)
            }
        }
    }

    override suspend fun fetchOldMessages() {
        if (canFetchMessages) {
            log("Fetching old messages")
            val newMessages = fetchOldMessagesSuspend()
            val updatedMessages = _messages.value + newMessages.reversed()
            _messages.emit(updatedMessages)
        }
    }

    private suspend fun fetchOldMessagesSuspend(): List<ChatMessage> = suspendCoroutine { continuation ->
        pubNub?.fetchMessages(
            channels = channels,
            page = PNBoundedPage(limit = NUMBER_OF_ITEMS, start = lastTimeToken),
            includeMeta = true,
            includeUUID = true,
            includeMessageActions = true
        )?.async { result, status ->
            if (!status.error) {
                result!!.channels.forEach { (channel, messages) ->
                    if (channel == channels.first()) {
                        val newMessages = mutableListOf<ChatMessage>()
                        messages
                            .filter { it.actions?.get("deleted") == null }
                            .onEach {
                                try {
                                    val message = gson.fromJson(it.message, ChatMessageDto::class.java)
                                    newMessages.add(message.toDomainModel(it.timetoken))
                                } catch (e: Exception) {
                                    log("Fetch old messages failed: ${e.stackTraceToString()}")
                                }
                            }
                        if (newMessages.isEmpty()) {
                            canFetchMessages = false
                        } else {
                            this.lastTimeToken = newMessages.first().dateTime
                        }
                        continuation.resume(newMessages)
                    }
                }
            } else {
                log("Fetch old messages failed: ${status.statusCode}")
                continuation.resume(emptyList())
            }
        } ?: run {
            log("Fetch old messages failed")
            continuation.resume(emptyList())
        }
    }

    override suspend fun sendMessage(
        text: String
    ) {
        pubNub?.publish(
            channels.first(),
            ChatMessageDto(
                id = "mid-${UUID.randomUUID()}",
                text = text,
                sender = null,
                type = DEFAULT,
                data = null,
                action = null
            ),
            shouldStore = true,
            usePost = true
        )?.single(
            onComplete = {
                log("sendMessage success: $text")
            },
            onError = { e ->
                log("sendMessage failed: ${e.localizedMessage} $text")
                if (e.isForbiddenError()) {
                    log("sendMessage failed: 403 $text")
                    onRefreshToken?.invoke()
                }
            }
        )
    }

    private fun Exception.isForbiddenError(): Boolean {
        return this is PubNubException && this.pubnubError == PubNubError.HTTP_ERROR && this.statusCode == 403
    }

    private suspend fun getMessageByToken(token: Long): ChatMessage? = suspendCoroutine { continuation ->
        pubNub?.fetchMessages(
            channels = channels,
            page = PNBoundedPage(limit = 0, end = token, start = token + 1),
            includeMeta = true,
            includeUUID = true
        )?.async { result, status ->
            if (!status.error) {
                result!!.channels.forEach { (channel, messages) ->
                    if (channel == channels.first()) {
                        messages.firstOrNull()?.let {
                            try {
                                val message = gson.fromJson(it.message, ChatMessageDto::class.java)
                                continuation.resume(message.toDomainModel(it.timetoken))
                            } catch (e: Exception) {
                                continuation.resume(null)
                            }
                        } ?: continuation.resume(null)
                    }
                }
            } else {
                continuation.resume(null)
            }
        } ?: continuation.resume(null)
    }

    override suspend fun setChannelData(channel: String, pubKey: String, subKey: String) {
        log("setting channel: $channel")
        this.channels = listOf(channel)
        this.subKey = subKey
        this.pubKey = pubKey
    }

    override fun setToken(token: String) {
        log("setting new token: $token")
        pubNub?.setToken(token)
        accessToken = token
    }

    override fun isUserBanned(): Boolean {
        return accessToken?.let {
            pubNub?.parseToken(it)?.resources?.channels?.get(channels.firstOrNull())?.write == false
        } ?: false
    }

    private fun ChatMessageDto.toDomainModel(dateTime: Long?): ChatMessage {
        return ChatMessage(
            id = this.id,
            text = this.text ?: "",
            author = this.sender?.toDomainModel(),
            dateTime = dateTime?.let { it / 10000L },
            timeToken = dateTime,
            canBeDeleted = userId != null && this.sender?.id == userId
        )
    }

    private fun ChatMessageAuthorDto.toDomainModel(): ChatMessageAuthor {
        return ChatMessageAuthor(
            id = this.id,
            name = this.name,
            profileImageUrl = this.profileUrl
        )
    }

    private suspend fun clearPinnedMessage() {
        log("clearing pinned message")
        _pinnedMessage.emit(PinnedMessage(null))
    }

    override fun release() {
        log("cleaning up")
        scope?.launch {
            _messages.emit(emptyList())
            _pinnedMessage.emit(PinnedMessage(null))
            parentJob?.cancel()
            cancel()
        }
        pubNub?.removeListener(pubNubListener)
        pubNub?.unsubscribeAll()
        pubNub = null
        accessToken = null
        lastTimeToken = null
        canFetchMessages = true
    }

    private fun log(message: String) {
        BuffLogger.log("$TAG $message")
    }

    companion object {
        private const val DEFAULT = "default"
        private const val NUMBER_OF_ITEMS = 50
        private const val TAG = "PubnubChatManager:"
    }
}