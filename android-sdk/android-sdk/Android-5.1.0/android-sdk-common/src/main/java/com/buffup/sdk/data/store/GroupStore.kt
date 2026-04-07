package com.buffup.sdk.data.store

import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.AnalyticsConstants
import com.buffup.sdk.common.analytics.EventParam
import com.buffup.sdk.data.SocketListener
import com.buffup.sdk.data.api.models.ApiError
import com.buffup.sdk.data.api.models.group.Group
import com.buffup.sdk.data.api.models.group.GroupUserKickData
import com.buffup.sdk.data.api.models.group.InviteCode
import com.buffup.sdk.data.api.models.socket.SocketMessage
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.group.GroupRepository
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.DataResult
    import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.group.JoinGroupUiState
import com.google.gson.Gson
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import timber.log.Timber
import java.net.HttpURLConnection

internal data class GroupStore(
    val analytics: Analytics,
    private val gson: Gson,
    private val socketChannelManager: ChannelManager,
    private val groupRepository: GroupRepository,
    internal val accountRepository: AccountRepository,
    private val clientName: String
) {
    val currentGroup = MutableStateFlow(Group.empty)
    val errorState = MutableStateFlow("")
    val leaderboardUsers = MutableStateFlow(Pair("", emptyList<StandingUser>()))

    private val pubNubListener: SocketListener by lazy { createCallback() }

    fun clear() {
        currentGroup.update { Group.empty }
    }

    fun getUserId(): String? {
        return accountRepository.getUserId()
    }

    fun initializeSubscriptionToGroup(groupId: String) {
        socketChannelManager.addChannelSubscription(
            channel = "broadcaster.${clientName.lowercase()}.friend-group.$groupId",
            subListener = pubNubListener
        )
    }

    private fun createCallback() = object : SocketListener(gson) {

        override fun message(socketMessage: SocketMessage, data: ByteArray) {
            if (socketMessage is SocketMessage.GroupUpdate) {
                GlobalScope.launch {
                    getGroupData(currentGroup.value.id)
                    getUserId()?.let {
                        getLeaderBoard(
                            currentGroup.value.id
                        )
                    }
                }
            }
        }
    }

    suspend fun getLatestGroup(userId: String?) {
        userId?.let {
            groupRepository.getLatestGroup(it)
                .catch { e -> errorState.update { e.localizedMessage ?: "" } }
                .collect { group ->
                    if (group == null) {
                        currentGroup.update { Group.empty }
                    } else {
                        initializeSubscriptionToGroup(group.id)
                        currentGroup.update { group.copy(isOwner = group.ownerId == userId) }
                    }
                }
        }
    }

    suspend fun createFriendsGroup() {
        groupRepository.createGroup()
            .catch { e ->
                errorState.update { e.localizedMessage ?: "" }
            }
            .collect { group ->
                analytics.track(
                    AnalyticsConstants.GroupEventParam.CREATE_GROUP_EVENT,
                    getGroupIdEventParam(group.id)
                )
                initializeSubscriptionToGroup(group.id)
                currentGroup.update { group }
            }
    }

    private fun getGroupIdEventParam(id: String): EventParam {
        return EventParam(
            AnalyticsConstants.GroupEventParam.GROUP_ID,
            id
        )
    }

    suspend fun getLeaderBoard(groupId: String) {
        groupRepository.getGroupLeaderboard(groupId).collect { result ->
            leaderboardUsers.update { result }
        }
    }

    suspend fun getGroupData(groupId: String) {
        groupRepository.getGroup(groupId = groupId, userId = getUserId()).collect { result ->
            when (result) {
                is DataResult.Failure -> {
                    if (result.error is HttpException && result.error.code() == HttpURLConnection.HTTP_NOT_FOUND
                    ) {
                        currentGroup.update { Group.empty.copy(isRemoved = true) }
                    }
                    errorState.update {
                        result.error.message ?: ""
                    }
                }
                is DataResult.Success -> {
                    currentGroup.update {
                        result.data.copy(
                            isOwner = result.data.ownerId == getUserId(),
                        )
                    }
                }
            }
        }
    }

    suspend fun deleteGroup() {
        val group = currentGroup.value
        groupRepository.deleteGroup(groupId = group.id)
            .collect { result ->
                currentGroup.update { Group.empty }
                val response = result is CompletableDataResult.Success
            }
    }

    suspend fun leaveGroup() {
        val group = currentGroup.value
        groupRepository.leaveGroup(groupId = group.id)
            .collect { result ->
                val response = result is CompletableDataResult.Success
                if (response) {
                    analytics.track(
                        AnalyticsConstants.GroupEventParam.GROUP_LEFT_EVENT,
                        getGroupIdEventParam(group.id)
                    )
                }
                currentGroup.update { Group.empty }
            }
    }

    suspend fun unlockGroup(groupId: String) =
        groupRepository.changeGroupLockStatus(
            groupId = groupId,
            locked = false,
            userId = getUserId()
        )

    suspend fun lockGroup(groupId: String) =
        groupRepository.changeGroupLockStatus(
            groupId = groupId,
            locked = true,
            userId = getUserId()
        )

    suspend fun switchGroupLockState(groupId: String? = null, setLock: Boolean? = null) {
        val response = if (groupId != null && setLock != null) {
            if (setLock) lockGroup(groupId) else unlockGroup(groupId)
        } else {
            val group = currentGroup.value
            val isLocked = group.isLocked
            groupRepository.changeGroupLockStatus(
                groupId = group.id,
                locked = !isLocked,
                userId = getUserId()
            )
        }
        response.collect { result ->
            when (result) {
                is DataResult.Failure -> {
                    errorState.update { result.error.message ?: "" }
                }
                is DataResult.Success -> {
                    val group = result.data
                    currentGroup.update { currentGroup.value.copy(isLocked = group.isLocked) }
                }
            }
        }
    }

    suspend fun refreshInviteCode() {
        val group = currentGroup.value
        groupRepository.refreshGroupCode(groupId = group.id, userId = getUserId()).catch { ex ->
            Timber.e(ex)
            currentGroup.update { Group.empty }
            errorState.update { ex.message ?: "" }
        }.collect { result ->
            currentGroup.update { currentGroup.value.copy(inviteCode = group.inviteCode) }
        }
    }

    fun getGroupFromCode(code: String, onSuccess: (JoinGroupUiState.Joined) -> Unit) = flow {
        groupRepository.getGroupFromCode(code).collect { result ->
            when (result) {
                is DataResult.Success -> {
                    val state = joinGroup(inviteCode = InviteCode(code = code))
                    if (state is JoinGroupUiState.Joined) {
                        onSuccess(state)
                    } else {
                        emit(state)
                    }
                }
                is DataResult.Failure -> {
                    emit(JoinGroupUiState.CodeVerificationError)
                }
            }
        }
    }

    private suspend fun joinGroup(inviteCode: InviteCode): JoinGroupUiState {
        when (val result =
            groupRepository.joinGroup(userId = getUserId(), inviteCode = inviteCode)) {
            is DataResult.Failure -> {
                val error = (result.error as? ApiError)
                return if (error != null && error.error.equals(
                        Constants.GROUP_FULL.lowercase(),
                        true
                    )
                ) {
                    JoinGroupUiState.GroupJoinError(Constants.GROUP_FULL)
                } else if ((result.error as? HttpException)?.code() == GROUP_IS_FULL_ERROR_CODE) {
                    JoinGroupUiState.GroupIsLockedError
                } else {
                    JoinGroupUiState.GroupJoinError(result.error.message ?: "")
                }
            }
            is DataResult.Success -> {
                analytics.track(
                    AnalyticsConstants.GroupEventParam.JOIN_GROUP_EVENT,
                    getGroupIdEventParam(result.data.id)
                )
                initializeSubscriptionToGroup(result.data.id)
                return JoinGroupUiState.Joined(result.data)
            }
        }
    }

    suspend fun getChatToken() = groupRepository.exchangeChatToken()

    suspend fun kickUserFromGroup(userId: String) {
        val group = currentGroup.value
        groupRepository.kickMemberFromGroup(group.id, userId).collect { result ->
            if (result is DataResult.Success) {
                currentGroup.update { result.data }
            }
        }
    }

    fun checkIfUserCanBeKickedFromGroup(userId: String): GroupUserKickData {
        if (currentGroup.value.isOwner.not()) {
            return GroupUserKickData(groupId = null, canBeKicked = false)
        }
        return GroupUserKickData(
            groupId = currentGroup.value.id,
            canBeKicked = leaderboardUsers.value.second.firstOrNull { it.id == userId } != null)
    }

    companion object {
        private const val GROUP_IS_FULL_ERROR_CODE = 412
    }
}
