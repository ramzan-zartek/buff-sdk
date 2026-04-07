package com.buffup.sdk.ui.group

import androidx.paging.PagingData
import com.buffup.sdk.BuildConfig
import com.buffup.sdk.common.tickerFlow
import com.buffup.sdk.data.api.models.auth.isGuest
import com.buffup.sdk.data.api.models.group.Group
import com.buffup.sdk.data.api.models.group.GroupInformation
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.data.repositories.buffs.BuffsRepository
import com.buffup.sdk.data.repositories.chat.ChatRepository
import com.buffup.sdk.data.store.GroupStore
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.chat.MessageData
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.log.BuffLogger
import com.pubnub.api.PNConfiguration
import com.pubnub.api.PubNub
import com.pubnub.api.PubNub.Companion.generateUUID
import com.pubnub.api.models.consumer.objects.membership.ChannelMembershipInput
import com.pubnub.components.chat.ui.component.member.MemberUi
import com.pubnub.components.chat.ui.component.message.MessageUi
import com.pubnub.framework.util.toIsoString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.*
import kotlin.time.DurationUnit
import kotlin.time.toDuration

internal data class GroupUiState(
    val group: Group = Group.empty,
    val error: String = "",
    val newMessage: Boolean = false
) {
    fun isPartOfGroup() = group.id.isNotEmpty()
}

internal data class JoinGroupUiScreenState(
    val joinState: JoinGroupUiState = JoinGroupUiState.Default,
    val inProgress: Boolean = false,
)

internal sealed class JoinGroupUiState {
    data class Joined(val group: Group) : JoinGroupUiState()
    object Default : JoinGroupUiState()
    object ReadyToBeVerified : JoinGroupUiState()
    object CodeVerificationError : JoinGroupUiState()
    data class Verified(val information: GroupInformation) : JoinGroupUiState()
    data class GroupJoinError(val error: String) : JoinGroupUiState()

    object GroupIsLockedError : JoinGroupUiState()
}

internal data class LeaderboardUiState(
    val group: Group = Group.empty,
    val leaderboardId: String? = null,
    val standingUsers: List<StandingUser> = emptyList(),
    val error: String = "",
)

internal data class ChatUiState(
    val messages: List<MessageUi> = emptyList(),
    val subscribed: Boolean = false,
    val getOldMessages: Boolean = true
)

internal class GroupViewModel(
    private val buffsRepository: BuffsRepository,
    private val groupStore: GroupStore,
    private val userDataStore: UserDataStore,
    private val chatRepository: ChatRepository
) : GroupBaseViewModel(groupStore = groupStore) {

    // UI state exposed to the UI
    private val _groupUiState = MutableStateFlow(GroupUiState())
    val groupUiState: StateFlow<GroupUiState> = _groupUiState.asStateFlow()

    // UI state exposed to the UI
    private val _leaderboardUiStateState = MutableStateFlow(LeaderboardUiState())
    val leaderboardUiStateState: StateFlow<LeaderboardUiState> =
        _leaderboardUiStateState.asStateFlow().mapState {
            it.copy(group = it.group.copy(isOwner = it.group.ownerId == groupStore.getUserId()))
        }

    // UI join group state exposed to the UI
    private val _joinGroupUiState: MutableStateFlow<JoinGroupUiScreenState> =
        MutableStateFlow(JoinGroupUiScreenState())
    val joinGroupUiState = _joinGroupUiState.asStateFlow()

    // Chat state exposed to the UI
    private val _messages: MutableStateFlow<ChatUiState> =
        MutableStateFlow(ChatUiState())
    val messages: StateFlow<PagingData<MessageUi>>
        get() = _messages.map { PagingData.from(it.messages) }
            .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    private var jobList = mutableListOf<Job>()

    private var listenForMessagesJob: Job? = null
    private var refreshChatTokenJob: Job? = null

    var chatIsOpen: Boolean = false
        set(value) {
            field = value
            if (value) {
                _groupUiState.update {
                    it.copy(newMessage = false)
                }
            }
        }

    private val pubNub by lazy {
        PubNub(
            PNConfiguration(
                userId = com.pubnub.api.UserId(
                    groupStore.getUserId() ?: generateUUID()
                )
            ).apply {
                this.subscribeKey = BuildConfig.PUB_NUB_SUBSCRIBE_KEY
                this.publishKey = BuildConfig.PUB_NUB_PUBLISH_KEY
            }
        ).apply {
            val user = groupStore.accountRepository.getUser().value
            user.account?.let {
                setUUIDMetadata(
                    uuid = it.id,
                    name = it.displayName,
                    email = it.email,
                    custom = mapOf(Pair("nickname", it.displayName)),
                    profileUrl = it.avatarURL,
                    includeCustom = true,
                ).async { _, _ -> }
            }
        }
    }

    fun fetchGroupData() {
        viewModelScope.launch {
            groupStore.getLatestGroup(groupStore.getUserId())
            groupStore.getLeaderBoard(groupId = groupStore.currentGroup.value.id)
        }
    }

    fun getGroups() {
        viewModelScope.launch {
            groupStore.getLatestGroup(groupStore.getUserId())
        }
    }

    fun getDate(groupId: String) {
        jobList.forEach {
            it.cancel()
        }
        jobList.clear()
        jobList.add(
            viewModelScope.launch {
                groupStore.getGroupData(groupId)
            }
        )

        jobList.add(
            viewModelScope.launch {
                tickerFlow(15.toDuration(DurationUnit.SECONDS))
                    .collect {
                        groupStore.getLeaderBoard(groupId = groupId)
                    }
            }
        )

        jobList.add(
            viewModelScope.launch {
                buffsRepository.newBuffNotification()
                    .filterNotNull()
                    .filter { it.metadata.buffStatus != BuffStatus.QUESTION }
                    .collect {
                        groupStore.getLeaderBoard(groupId = groupId)
                    }
            }
        )
    }

    init {
        viewModelScope.launch {
            combine(
                groupStore.leaderboardUsers,
                groupStore.currentGroup,
                groupStore.errorState,
            ) { leaderboardPair, group, error ->
                LeaderboardUiState(
                    standingUsers = leaderboardPair.second,
                    group = group,
                    error = error
                )
            }.catch { ex -> Timber.e(ex) }.collect {
                _leaderboardUiStateState.value = it
            }
        }

        viewModelScope.launch {
            combine(groupStore.currentGroup, groupStore.errorState) { group, error ->
                GroupUiState(
                    group = group.copy(isOwner = group.ownerId == groupStore.getUserId()),
                    error = error,
                )
            }.collect {
                if (_groupUiState.value.userLeftGroup(it.group)) {
                    BuffLogger.log("Chat Pubnub unsubscribe = ${it.group.channelId}")
                    stopListeningForMessages()
                } else if (_groupUiState.value.userJoinedGroup(it.group)) {
                    it.group.channelId?.let { channelId ->
                        BuffLogger.log("Chat Pubnub subscribe = $channelId")
                        chatRepository.refreshChatToken().getOrNull()?.let { token ->
                            pubNub.setToken(token)
                            listenForMessages(channelId)
                        }
                    }
                }
                _groupUiState.value = it
            }
        }
        viewModelScope.launch { observeUserData() }
    }

    fun init() {
        fetchGroupData()
    }

    private fun refreshChatTokenPeriodically() {
        refreshChatTokenJob = viewModelScope.launch {
            tickerFlow(50.toDuration(DurationUnit.SECONDS))
                .collect {
                    BuffLogger.log("Chat getting chat token...")
                    groupStore.getChatToken()
                        .catch {
                            BuffLogger.log("Chat getChatToken: failure")
                        }
                        .collect {
                            BuffLogger.log("Chat getChatToken = $it")
                            pubNub.setToken(it)
                        }
                }
        }
    }

    private fun GroupUiState.userLeftGroup(newGroup: Group): Boolean {
        return !this.group.channelId.isNullOrEmpty() && newGroup.channelId.isNullOrEmpty()
    }

    private fun GroupUiState.userJoinedGroup(newGroup: Group): Boolean {
        return this.group.channelId.isNullOrEmpty() && !newGroup.channelId.isNullOrEmpty()
    }

    private suspend fun observeUserData() {
        userDataStore.loadUserData().catch { ex ->
            Timber.e(ex)
        }.collect { user ->
            val isGuestUser = user.isGuest()
            if (isGuestUser) {
                val uiState = _groupUiState.value
                if (uiState.isPartOfGroup()) {
                    _groupUiState.update { GroupUiState() }
                }
                groupStore.clear()
            }
        }
    }

    fun verifyCode(code: String, onSuccess: (JoinGroupUiState.Joined) -> Unit) {
        _joinGroupUiState.update { it.copy(inProgress = true) }
        viewModelScope.launch {
            groupStore.getGroupFromCode(code = code, onSuccess = onSuccess).collect { state ->
                _joinGroupUiState.update { it.copy(joinState = state, inProgress = false) }
            }
        }
    }

    fun onCodeChange(code: String) {
        val state = if (code.length >= 8) {
            JoinGroupUiState.ReadyToBeVerified
        } else {
            JoinGroupUiState.Default
        }
        _joinGroupUiState.update { it.copy(joinState = state, inProgress = false) }
    }

    fun resetJoinState() {
        _joinGroupUiState.update {
            it.copy(
                joinState = JoinGroupUiState.Default,
                inProgress = false
            )
        }
    }

    fun getPubnub(): PubNub = pubNub

    fun setReadCount(channelId: String) {
        getPubnub().setMemberships(
            uuid = groupStore.getUserId(),
            channels = listOf(object : ChannelMembershipInput {
                override val channel: String
                    get() = channelId
                override val custom: Any?
                    get() = mapOf(Pair("lastReadTimetoken", Date().time))
                override val status: String?
                    get() = null
            }),
            includeCount = true,
            includeCustom = true
        )
    }

    fun getUnReadCount(channelId: String) {
        getPubnub().getMemberships(
            uuid = groupStore.getUserId(),
            includeCustom = true,
            includeCount = true,
        ).async { result, status ->
            val channelData = result?.data?.find { it.channel?.id == channelId }
            val timestamp =
                (channelData?.custom as? Map<String, Long>)?.get("lastReadTimetoken") ?: 0
            getPubnub().messageCounts(listOf(channelId), channelsTimetoken = listOf(timestamp))
                .async { result, status ->
                    if (!status.error) {
                        result?.channels?.get(channelId)
                    }
                }
        }
    }

    fun sendMessage(channelId: String, text: String) {
        if (text.isEmpty()) return
        BuffLogger.log("Chat Sending message $channelId $text...")
        viewModelScope.launch(Dispatchers.IO) {
            chatRepository.sendMessage(text.replace("\n", "\\n"), channelId, pubNub)
        }
    }

    private fun MessageData.processMessage(channelId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (message.sender == null) {
                    Timber.d("Sender cannot be null")
                    return@launch
                }
                if (_messages.value.messages.find { it is MessageUi.Data && it.uuid == message.id } == null) {
                    updateMessageList(listOf(transformToMessageUiData(channelId)), true)
                }
            } catch (e: Exception) {
                Timber.d("Cannot map message", e)
            }
        }
    }

    private fun stopListeningForMessages() {
        BuffLogger.log("Chat stop listening for messages")
        pubNub.unsubscribeAll()
        _messages.update {
            it.copy(messages = emptyList(), getOldMessages = true, subscribed = false)
        }
        listenForMessagesJob?.cancel()
        refreshChatTokenJob?.cancel()
    }

    private fun listenForMessages(channelId: String) {
        BuffLogger.log("Chat listening for messages...")
        listenForMessagesJob = viewModelScope.launch(Dispatchers.IO) {
            if (_messages.value.getOldMessages) {
                BuffLogger.log("Chat Refreshing chat token...")
                chatRepository.refreshChatToken().getOrNull()?.let {
                    BuffLogger.log("Chat New token $it")
                    pubNub.setToken(it)
                }
                BuffLogger.log("Chat getting old messages...")
                val messages = chatRepository.fetchOldMessages(channelId, pubNub)
                try {
                    val list = messages.map { it.transformToMessageUiData(channelId) }
                    updateMessageList(list)
                    BuffLogger.log("Chat updating message list...")
                } catch (e: Exception) {
                    BuffLogger.log("Chat old messages error...")
                    e.printStackTrace()
                }
                if (!_messages.value.subscribed) {
                    pubNub.subscribe(listOf(channelId))
                    pubNub.grant(
                        read = true,
                        write = true,
                        manage = true,
                        delete = true,
                        channels = listOf(channelId)
                    )
                    chatRepository.getNewMessages(channelId, pubNub)
                        .onEach {
                            BuffLogger.log("Chat new message received ${it.message.text}")
                            it.processMessage(channelId)
                        }
                        .launchIn(this)
                }
                refreshChatTokenPeriodically()
                _messages.update {
                    it.copy(subscribed = true, getOldMessages = false)
                }
            }
        }
    }

    private fun updateMessageList(newMessages: List<MessageUi.Data>, newMessage: Boolean = false) {
        BuffLogger.log("Chat Updating message list...")
        _messages.update { uiState ->
            val newList = uiState.messages.toMutableList().apply {
                addAll(newMessages)
            }
            BuffLogger.log("Chat updateMessageList 1...")
            val sortedList =
                newList.sortedByDescending { if (it is MessageUi.Data) it.timetoken else -1L }
            uiState.copy(messages = sortedList)
        }
        if (!chatIsOpen && newMessage) {
            BuffLogger.log("Chat updateMessageList 2...")
            _groupUiState.update {
                it.copy(newMessage = true)
            }
        }
    }

    private fun MessageData.transformToMessageUiData(channelId: String): MessageUi.Data {
        return MessageUi.Data(
            uuid = message.id ?: UUID.randomUUID().toString(),
            publisher = MemberUi.Data(
                id = message.sender?.id ?: UUID.randomUUID().toString(),
                name = message.sender?.name,
                profileUrl = message.sender?.profileUrl ?: ""
            ),
            channel = channelId,
            text = message.text.replace("\\n", "\n"),
            createdAt = message.createdAt ?: System.currentTimeMillis().toIsoString(),
            timetoken = timeToken,
            isSending = false,
            isDelivered = true,
            reactions = emptyList(),
            contentType = message.type ?: DEFAULT,
            content = null,
            custom = null
        )
    }

    fun kickUser(userId: String) {
        viewModelScope.launch {
            groupStore.kickUserFromGroup(userId)
        }
    }

    fun <T, K> StateFlow<T>.mapState(
        transform: (data: T) -> K
    ): StateFlow<K> {
        return mapLatest {
            transform(it)
        }
            .stateIn(viewModelScope, SharingStarted.Eagerly, transform(value))
    }

    companion object {
        private const val DEFAULT = "default"
    }
}
