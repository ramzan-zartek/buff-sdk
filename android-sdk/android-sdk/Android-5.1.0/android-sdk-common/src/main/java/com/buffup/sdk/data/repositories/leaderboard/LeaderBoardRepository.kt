package com.buffup.sdk.data.repositories.leaderboard

import android.util.Log
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.LeaderBoardViewStandings
import com.buffup.sdk.data.SimpleSubscriptionEventListener
import com.buffup.sdk.data.api.models.auth.toStandingUserAccount
import com.buffup.sdk.data.api.models.leaderboard.LeaderboardStandingDto
import com.buffup.sdk.data.api.models.leaderboard.StandingMethod
import com.buffup.sdk.data.api.models.leaderboard.toDomainModel
import com.buffup.sdk.data.api.models.socket.LeaderboardUpdateSocketMessage
import com.buffup.sdk.data.api.models.socket.ProviderUpdateSocketMessage
import com.buffup.sdk.data.api.services.LeaderBoardService
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.domain.model.LeaderboardEntity
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import timber.log.Timber

internal interface LeaderBoardRepository {

    suspend fun getLeaderBoards(): Flow<DataResult<List<LeaderboardEntity>>>

    suspend fun getLeaderboardsStandings(leaderboardIds: List<String>, groupId: String?):
            Flow<Map<String, LeaderBoardViewStandings>>

    suspend fun observeUserSettings()

    suspend fun getLeaderboardIds(): List<String>

    suspend fun observeLeaderboardChanges(): Flow<String>

    suspend fun getSingleLeaderboard(leaderboardId: String): DataResult<LeaderboardEntity>
}

internal class LeaderBoardRepositoryImpl(
    private val gson: Gson,
    private val leaderBoardService: LeaderBoardService,
    private val accountRepository: AccountRepository,
    private val settingsDataStore: SettingsDataStore,
    private val streamId: String,
    private val channelManager: ChannelManager,
    private val clientName: String,
    job: Job
) : LeaderBoardRepository {

    private var userPreferredLanguage: Language = Constants.Language.Fallback
    private var leaderboardIds: List<String> = emptyList()
    private var leaderboardUpdateFlow = MutableSharedFlow<String>()
    private val coroutineScope = CoroutineScope(Dispatchers.IO + job)

    override suspend fun observeUserSettings() {
        settingsDataStore.loadUserSettings().catch { ex ->
            Timber.e(ex)
        }.collect { userSettings ->
            userPreferredLanguage = userSettings?.language ?: userPreferredLanguage
        }
    }

    override suspend fun getLeaderBoards(): Flow<DataResult<List<LeaderboardEntity>>> {
        return flow {
            kotlin.runCatching {
                leaderBoardService.getLeaderboards(streamId)
            }.fold(
                onSuccess = { list ->
                    val leaderboardList = list.map { it.toDomainModel(gson) }
                    leaderboardIds = list.map { it.id }
                    emit(DataResult.Success(leaderboardList))
                },
                onFailure = { throwable ->

                    if (throwable is HttpException) {
                        val code = throwable.code()
                        val errorBody = throwable.response()?.errorBody()?.string()

                        Timber.e("LEADERBOARD ERROR CODE = $code")
                        Timber.e("LEADERBOARD ERROR BODY = $errorBody")
                    } else {
                        Timber.e("LEADERBOARD UNKNOWN ERROR = ${throwable.message}")
                    }

                    emit(DataResult.Failure(throwable))
                }
            )
        }
    }

    private suspend fun getLeaderBoardsStandings(
        currentUserId: String?,
        leaderboardId: String,
        groupId: String?
    ): Pair<String, List<StandingUser>> {
        return coroutineScope {
            val standings = async {
                try {
                    leaderBoardService.getLeaderBoardStandings(streamId, leaderboardId, groupId)
                } catch (ignored: Exception) {
                    emptyList()
                }
            }.await()
            if (standings.isEmpty()) {
                return@coroutineScope leaderboardId to emptyList<StandingUser>()
            }

            val currentUserStandingResponse = async {
                kotlin.runCatching {
                    if (currentUserId.isNullOrBlank()) null
                    else leaderBoardService.getStandingForUser(
                        streamId = streamId,
                        leaderboardId = leaderboardId,
                        userId = currentUserId,
                        groupId = groupId
                    )
                }
            }

            var currentUserStanding = standings.find { it.userId == currentUserId }
                ?: currentUserStandingResponse.await().getOrNull()

            Timber.v("leaderboard: leaderboardID $leaderboardId")
            Timber.v("leaderboard: entityId $currentUserId")
            Timber.v("leaderboard: currentUserStanding $currentUserStanding")

            if (currentUserStanding == null) {
                currentUserStanding = listOfNotNull(accountRepository.getUserId())
                    .getRandomStandings()
                    .firstOrNull()?.copy(
                        position = standings.size + 1,
                        rank = standings.size + 1,
                        points = 0
                    )
            }

            val leaderboardUsersIds =
                standings.map { it.userId }

            var leaderboardUserMap =
                accountRepository.getUsersFromIds(leaderboardUsersIds.toList())
                    .associateBy { it.id }

            var gameStandingsResult = standings

            if (!leaderboardUsersIds.contains(currentUserId) && currentUserStanding != null) {
                val currentUserAccount = accountRepository.getUser().value.account
                currentUserAccount?.let { account ->
                    leaderboardUserMap = leaderboardUserMap.toMutableMap().apply {
                        put(account.id, account.toStandingUserAccount())
                    }
                }
                gameStandingsResult = standings + currentUserStanding
            }

            leaderboardId to gameStandingsResult.toDomainModel(
                leaderboardUserMap,
                accountRepository.getUserId().orEmpty(),
                streamId
            )
        }
    }

    override suspend fun getLeaderboardsStandings(leaderboardIds: List<String>, groupId: String?): Flow<Map<String, LeaderBoardViewStandings>> {
        return coroutineScope {
            val scope = CoroutineScope(this.coroutineContext + SupervisorJob())
            flow {
                val currentUserId = accountRepository.getUserId()
                val result = kotlin.runCatching {
                    leaderboardIds.map {
                        return@map scope.async(Dispatchers.IO) {
                            getLeaderBoardsStandings(
                                currentUserId = currentUserId,
                                leaderboardId = it,
                                groupId = groupId
                            )
                        }
                    }.awaitAll().toMap()
                }
                result.fold(
                    onSuccess = {
                        emit(it)
                    }, onFailure = {
                        Timber.e(it)
                        emit(emptyMap())
                    }
                )
            }
        }
    }

    override suspend fun getLeaderboardIds(): List<String> {
        return leaderboardIds
    }

    override suspend fun observeLeaderboardChanges(): Flow<String> {
        channelManager.addChannelSubscription(
            channel = "broadcaster.$clientName.streams.$streamId.leaderboards.updated",
            subListener = object : SimpleSubscriptionEventListener() {
                override fun onMessageReceived(socketMessage: String, data: ByteArray) {
                    try {
                        val message = gson.fromJson(
                            socketMessage,
                            LeaderboardUpdateSocketMessage::class.java
                        )
                        coroutineScope.launch {
                            leaderboardUpdateFlow.emit(message.id)
                        }
                    } catch (e: Exception) {
                        BuffLogger.log("Failed to parse leaderboard update socket message ${e.stackTrace}")
                    }
                }
            }
        )
        return leaderboardUpdateFlow
    }

    override suspend fun getSingleLeaderboard(leaderboardId: String): DataResult<LeaderboardEntity> {
        return kotlin.runCatching {
            leaderBoardService.getLeaderBoard(streamId, leaderboardId).toDomainModel(gson)
        }.fold(
            onSuccess = {
                DataResult.Success(it)
            },
            onFailure = {
                DataResult.Failure(it)
            }
        )
    }
}

private fun List<String>.getRandomStandings(): List<LeaderboardStandingDto> {
    return this.mapIndexed { index, item ->
        LeaderboardStandingDto(
            userId = item,
            points = IntRange(0, 100).random(),
            rank = index,
            position = index,
            method = StandingMethod.RANKED
        )
    }
}