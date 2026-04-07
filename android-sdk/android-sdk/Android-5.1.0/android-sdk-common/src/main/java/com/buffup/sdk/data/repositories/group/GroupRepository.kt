@file:Suppress("MaximumLineLength", "MaxLineLength")

package com.buffup.sdk.data.repositories.group

import com.buffup.sdk.common.extensions.tryAsApiError
import com.buffup.sdk.data.api.models.group.*
import com.buffup.sdk.data.api.services.GroupService
import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepository
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.leaderboard.StandingUser
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import timber.log.Timber

internal interface GroupRepository {

    suspend fun createGroup(): Flow<Group>

    suspend fun getGroups(userId: String): Flow<List<Group>>

    suspend fun getLatestGroup(userId: String): Flow<Group?>

    suspend fun getGroup(groupId: String, userId: String?): Flow<DataResult<Group>>

    suspend fun getGroupFromCode(code: String): Flow<DataResult<GroupInformation>>

    suspend fun joinGroup(userId: String?, inviteCode: InviteCode): DataResult<Group>

    suspend fun refreshGroupCode(userId: String?, groupId: String): Flow<Group>

    suspend fun changeGroupLockStatus(userId: String?, groupId: String, locked: Boolean): Flow<DataResult<Group>>

    suspend fun deleteGroup(groupId: String): Flow<CompletableDataResult>

    suspend fun leaveGroup(groupId: String): Flow<CompletableDataResult>

    suspend fun exchangeChatToken(): Flow<String>

    suspend fun getGroupLeaderboard(groupId: String): Flow<Pair<String, List<StandingUser>>>

    suspend fun kickMemberFromGroup(groupId: String, userid: String): Flow<DataResult<Group>>
}

internal class GroupRepositoryImp(
    private val groupService: GroupService,
    private val leaderBoardRepository: LeaderBoardRepository,
    private val gson: Gson
) : GroupRepository {

    override suspend fun createGroup(): Flow<Group> {
        return flow {
            val result = groupService.createGroup()
            emit(result.toDomainModel())
        }
    }

    override suspend fun getLatestGroup(userId: String): Flow<Group?> {
        return flow {
            val result = groupService.getGroups(userId)
            val group = result.groups.firstOrNull()
            if (group != null) {
                val groupMembers = groupService.getGroupMembers(groupId = group.id)
                emit(group.copy(members = groupMembers.members).toDomainModel(userId))
            } else {
                emit(null)
            }
        }
    }

    override suspend fun getGroups(userId: String): Flow<List<Group>> {
        return flow {
            val result = groupService.getGroups(userId)
            emit(result.groups.map { it.toDomainModel(userId) })
        }
    }

    override suspend fun getGroup(groupId: String, userId: String?): Flow<DataResult<Group>> {
        return flow {
            try {
                val result = groupService.getGroup(groupId)
                emit(DataResult.Success(result.toDomainModel(userId)))
            } catch (e: Exception) {
                emit(DataResult.Failure(e))
            }
        }
    }

    override suspend fun getGroupFromCode(code: String): Flow<DataResult<GroupInformation>> {
        return flow {
            try {
                val result = groupService.getGroupFromCode(code)
                emit(DataResult.Success(result))
            } catch (e: Exception) {
                emit(DataResult.Failure(e))
            }
        }
    }

    override suspend fun joinGroup(
        userId: String?,
        inviteCode: InviteCode,
    ): DataResult<Group> {
        return try {
            val result = groupService.joinGroup(
                code = inviteCode
            )
            DataResult.Success(result.toDomainModel(userId))
        } catch (e: Exception) {
            DataResult.Failure(e)
        }
    }

    override suspend fun refreshGroupCode(
        userId: String?,
        groupId: String
    ): Flow<Group> {
        return flow {
            val result = groupService.refreshGroupCode(groupId = groupId)
            emit(result.toDomainModel(userId))
        }
    }

    override suspend fun changeGroupLockStatus(
        userId: String?,
        groupId: String,
        locked: Boolean
    ): Flow<DataResult<Group>> {
        return flow {
            try {
                val result =
                    groupService.changeGroupLockStatus(groupId = groupId, LockGroupRequest(locked))
                emit(DataResult.Success(result.toDomainModel()))
            } catch (ex: Exception) {
                val error = ex.tryAsApiError(gson)
                emit(DataResult.Failure(error))
            }
        }
    }

    override suspend fun deleteGroup(groupId: String): Flow<CompletableDataResult> {
        return flow {
            try {
                groupService.deleteGroup(groupId = groupId)
                emit(CompletableDataResult.Success)
            } catch (ex: Exception) {
                Timber.e(ex)
                emit(CompletableDataResult.Failure(ex))
            }
        }
    }

    override suspend fun leaveGroup(groupId: String): Flow<CompletableDataResult> {
        return flow {
            try {
                groupService.leaveGroup(groupId = groupId)
                emit(CompletableDataResult.Success)
            } catch (ex: Exception) {
                Timber.e(ex)
                emit(CompletableDataResult.Failure(ex))
            }
        }
    }

    override suspend fun exchangeChatToken(): Flow<String> {
        return flow {
            val result = groupService.exchangeChatToken()
            emit(result.token)
        }
    }

    override suspend fun getGroupLeaderboard(groupId: String): Flow<Pair<String, List<StandingUser>>> {
        val leaderboardId = leaderBoardRepository.getLeaderboardIds().firstOrNull()
        return leaderboardId?.let { id ->
            leaderBoardRepository.getLeaderboardsStandings(listOf(id), groupId).map {
                id to (it[id] ?: emptyList())
            }
        } ?: flowOf("" to emptyList())
    }

    override suspend fun kickMemberFromGroup(
        groupId: String,
        userid: String
    ): Flow<DataResult<Group>> {
        return flow {
            try {
                val result = groupService.kickMemberFromGroup(groupId, userid)
                emit(DataResult.Success(result.toDomainModel()))
            } catch (e: Exception) {
                emit(DataResult.Failure(e))
            }
        }
    }

    companion object {

        private const val DEFAULT_SIZE = 25
    }
}
