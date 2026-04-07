package com.buffup.sdk.data.repositories.globalchat

import com.buffup.sdk.data.SimpleSubscriptionEventListener
import com.buffup.sdk.data.api.services.GlobalChatService
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.managers.PubnubChatManager
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.domain.model.globalchat.ChatConfig
import com.buffup.sdk.domain.model.globalchat.ChatMessage
import com.buffup.sdk.domain.model.globalchat.PinnedMessage
import com.buffup.sdk.domain.model.globalchat.SlowModeLimitReachedException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface GlobalChatRepository {

    val messages: StateFlow<List<ChatMessage>>
    val pinnedMessage: StateFlow<PinnedMessage>
    val chatTitle: StateFlow<String>
    val isBanned: StateFlow<Boolean>
    val chatConfig: StateFlow<ChatConfig>
    var slowModeValue: Int

    suspend fun startChat()

    suspend fun fetchOldMessages()

    suspend fun sendMessage(text: String): Result<Unit>

    suspend fun fetchConfig()

    suspend fun observeConfigUpdates()

    suspend fun deleteMessage(messageId: Long): Result<Unit>

    suspend fun expandPinnedMessage(expand: Boolean)
    fun release()
}

internal class GlobalChatRepositoryImpl(
    private val streamId: String,
    private val clientName: String,
    private val globalChatService: GlobalChatService,
    private val pubnubChatManager: PubnubChatManager,
    private val accountRepository: AccountRepository,
    private val globalChatDataStore: GlobalChatDataStore,
    private val userDataStore: UserDataStore,
    private val channelManager: ChannelManager,
    job: Job
) : GlobalChatRepository {

    override val messages: StateFlow<List<ChatMessage>> = pubnubChatManager.messages
    override val pinnedMessage: StateFlow<PinnedMessage> = pubnubChatManager.pinnedMessage

    private val _chatTitle: MutableStateFlow<String> = MutableStateFlow("")
    override val chatTitle: StateFlow<String> = _chatTitle

    private val _isBanned: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isBanned: StateFlow<Boolean> = _isBanned

    private val _chatConfig: MutableStateFlow<ChatConfig> = MutableStateFlow(ChatConfig(false, false, true, 0, true))
    override val chatConfig: StateFlow<ChatConfig> = _chatConfig

    private var parentJob: Job? = null
    private var scope: CoroutineScope? = null
    private var isInitialized: Boolean = false
    private var firstMessageWasSent: Boolean = false
    private val coroutineScope = CoroutineScope(Dispatchers.IO + job)

    override var slowModeValue: Int = 0
    override suspend fun startChat() {
        parentJob = SupervisorJob()
        scope = CoroutineScope(Dispatchers.IO + parentJob!!)
        scope?.launch {
            userDataStore.loadUserData().collect { user ->
                user.account?.let { account ->
                    if (!isInitialized) {
                        isInitialized = true
                        val token = runCatching { globalChatService.exchangeToken(streamId) }.getOrNull()?.token
                        if (token != null) {
                            pubnubChatManager.initialize(
                                userId = accountRepository.getUserId()!!,
                                displayName = account.displayName,
                                email = account.email,
                                profileImageUrl = account.avatarURL,
                                token = token
                            )
                            _isBanned.update { pubnubChatManager.isUserBanned() }
                        }
                    }
                    pubnubChatManager.onRefreshToken = {
                        scope?.launch {
                            val token = runCatching { globalChatService.exchangeToken(streamId) }.getOrNull()?.token
                            if (token != null) {
                                pubnubChatManager.setToken(token)
                                _isBanned.update { pubnubChatManager.isUserBanned() }
                            }
                        }
                    }
                }
            }
        }
        scope?.launch {
            globalChatDataStore.isPinnedMessageExpanded().collect {
                _chatConfig.emit(_chatConfig.value.copy(pinnedMessageIsExpanded = it))
            }
        }
    }

    override suspend fun fetchOldMessages() {
        pubnubChatManager.fetchOldMessages()
    }

    override suspend fun sendMessage(text: String): Result<Unit> {
        if (firstMessageWasSent.not()) {
            getSlowModeTimerValueAfterLastMessageWasSent()?.let {
                return Result.failure(SlowModeLimitReachedException(it))
            }
        }
        val currentTime = System.currentTimeMillis()
        val result = runCatching { pubnubChatManager.sendMessage(text) }
        if (result.isSuccess) {
            firstMessageWasSent = true
            globalChatDataStore.saveLastSentMessageTime(streamId, currentTime)
        }
        return result
    }

    private suspend fun getSlowModeTimerValueAfterLastMessageWasSent(): Long? {
        val lastSentMessageTime = globalChatDataStore.getLastSentMessageTime(streamId) ?: return null
        val offset = (System.currentTimeMillis() - lastSentMessageTime) / 1000
        return if (offset > slowModeValue) {
            null
        } else {
            slowModeValue - offset
        }
    }

    override suspend fun observeConfigUpdates() {
        fetchConfig()
        channelManager.addChannelSubscription(
            channel = "broadcaster.$clientName.streams.$streamId.chat.updated",
            subListener = object : SimpleSubscriptionEventListener() {
                override fun onMessageReceived(socketMessage: String, data: ByteArray) {
                    coroutineScope.launch {
                        fetchConfig()
                    }
                }
            }
        )
    }

    override suspend fun fetchConfig() {
        kotlin.runCatching {
            globalChatService.getChatConfig(streamId)
        }.fold(
            onSuccess = { config ->
                pubnubChatManager.setChannelData(
                    config.channelData.channelName,
                    config.channelData.pubKey,
                    config.channelData.subKey
                )
                _chatTitle.update { config.name }
                slowModeValue = config.slowMode ?: 0
                _chatConfig.emit(
                    _chatConfig.value.copy(
                        enabled = config.enabled,
                        visible = config.visible,
                        isInitial = false,
                        slowModeValue = slowModeValue
                    )
                )
            },
            onFailure = {
                _chatConfig.emit(_chatConfig.value.copy(enabled = false, visible = false, isInitial = false, slowModeValue = 0))
            }
        )
    }

    override suspend fun deleteMessage(messageId: Long): Result<Unit> {
        return kotlin.runCatching { globalChatService.deleteMessage(streamId, messageId) }
    }

    override suspend fun expandPinnedMessage(expand: Boolean) {
        globalChatDataStore.setPinnedMessageIsExpanded(expand)
    }

    override fun release() {
        pubnubChatManager.onRefreshToken = null
        pubnubChatManager.release()
        scope?.launch {
            _isBanned.emit(false)
            parentJob?.cancel()
            cancel()
        }
        isInitialized = false
        slowModeValue = 0
        firstMessageWasSent = false
    }
}