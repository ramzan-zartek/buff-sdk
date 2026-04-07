package com.buffup.sdk.ui.leaderboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.R
import com.buffup.sdk.common.LeaderBoardViewStandings
import com.buffup.sdk.common.tickerFlow
import com.buffup.sdk.data.api.models.group.GroupUserKickData
import com.buffup.sdk.data.repositories.buffs.BuffsRepository
import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepository
import com.buffup.sdk.data.repositories.score.ScoreRepository
import com.buffup.sdk.data.store.GroupStore
import com.buffup.sdk.domain.model.*
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.time.DurationUnit
import kotlin.time.toDuration

internal data class LeaderboardUIState(
    val leaderboardsStandings: Map<String, LeaderBoardViewStandings>,
    val leaderBoards: List<LeaderboardUiModel>,
    val leaderBoardError: String?
) {

    fun getLeaderboardIds() = leaderBoards.map { it.leaderboard.id }

    companion object {
        val Empty = LeaderboardUIState(
            leaderBoards = emptyList(),
            leaderBoardError = null,
            leaderboardsStandings = emptyMap(),
        )
    }
}

internal data class LeaderboardUiModel(
    val leaderboard: LeaderboardEntity,
    val snackBar: LeaderboardSnackBar?
)

internal data class LeaderboardSnackBar(
    val backgroundColor: Long,
    val iconRes: Int? = null,
    val text: Int,
    val bits: Int? = null
)

internal class LeaderBoardViewModel(
    private val scoreRepository: ScoreRepository,
    private val leaderBoardRepository: LeaderBoardRepository,
    private val buffsRepository: BuffsRepository,
    private val groupStore: GroupStore,
    private val workDispatcher: CoroutineDispatcher
) : BaseViewModel() {

    private val _leaderBoardUIState = MutableLiveData<LeaderboardUIState>()
    val leaderBoardUIState: LiveData<LeaderboardUIState> = _leaderBoardUIState

    private var standingsJob: Job? = null

    init {
        viewModelScope.launch {
            buffsRepository.newBuffNotification()
                .filterNotNull()
                .filter { it.metadata.buffStatus != BuffStatus.QUESTION }
                .collect {
                    getLeaderBoardStandings()
                }
        }

        viewModelScope.launch {
            groupStore.getLatestGroup(groupStore.getUserId())
        }

        getLeaderBoardAndStandings()
        viewModelScope.launch {
            leaderBoardRepository.observeLeaderboardChanges()
                .collect {
                    getLeaderBoardAndStandings()
                }
        }
    }

    private fun getLeaderBoardStandings() = viewModelScope.launch(context = workDispatcher) {
        leaderBoardRepository.getLeaderboardsStandings(_leaderBoardUIState.value?.getLeaderboardIds() ?: emptyList(), null).map { standings ->
            val state = _leaderBoardUIState.value
            return@map state?.let {
                state.copy(
                    leaderboardsStandings = standings
                )
            } ?: LeaderboardUIState(
                leaderBoards = emptyList(),
                leaderBoardError = null,
                leaderboardsStandings = standings
            )
        }.collect { uiState ->
            _leaderBoardUIState.postValue(uiState)
            val firstFreeLeaderboardId = uiState.leaderBoards.firstOrNull { it.leaderboard.isFree() }?.leaderboard?.id
            if (uiState.leaderboardsStandings.containsKey(firstFreeLeaderboardId)) {
                val currentUser = uiState.leaderboardsStandings[firstFreeLeaderboardId]
                    ?.find { user -> user.currentUser }
                currentUser?.let { user -> scoreRepository.setPoints(user.points) }
            }
        }
    }

    fun getLeaderBoardAndStandings() = viewModelScope.launch(context = workDispatcher) {
        leaderBoardRepository.getLeaderBoards().flatMapConcat { leaderboardsResult ->
            if (leaderboardsResult is DataResult.Success) {
                leaderBoardRepository.getLeaderboardsStandings(leaderboardsResult.data.map { it.id }, null).map {
                    LeaderboardUIState(
                        leaderBoards = leaderboardsResult.getOrNull()?.map { leaderboard -> leaderboard.wrap() } ?: emptyList(),
                        leaderBoardError = null,
                        leaderboardsStandings = it
                    )
                }
            } else {
                flowOf(_leaderBoardUIState.value ?: LeaderboardUIState.Empty)
            }
        }.collect { uiState ->
            _leaderBoardUIState.postValue(uiState)
            val firstFreeLeaderboardId = uiState.leaderBoards.firstOrNull { it.leaderboard.isFree() }?.leaderboard?.id
            if (uiState.leaderboardsStandings.containsKey(firstFreeLeaderboardId)) {
                val currentUser = uiState.leaderboardsStandings[firstFreeLeaderboardId]
                    ?.find { user -> user.currentUser }
                currentUser?.let { user -> scoreRepository.setPoints(user.points) }
            }
            fetchStandingsPeriodically()
        }
    }

    private fun fetchStandingsPeriodically() {
        standingsJob?.cancel()
        standingsJob = viewModelScope.launch {
            tickerFlow(15.toDuration(DurationUnit.SECONDS))
                .collect {
                    getLeaderBoardStandings()
                }
        }
    }

    fun checkIfUserCanBeKickedFromGroup(userId: String): GroupUserKickData {
        return groupStore.checkIfUserCanBeKickedFromGroup(userId)
    }

    fun updateCurrentDisplayName(displayName: String) {
        _leaderBoardUIState.value?.leaderboardsStandings?.forEach {
            it.value.firstOrNull { user ->
                user.currentUser
            }?.displayName = displayName
        }
        _leaderBoardUIState.value = _leaderBoardUIState.value
    }

    fun refresh(delay: Long = 2000L) {
        viewModelScope.launch {
            delay(delay)
            getLeaderBoardAndStandings()
        }
    }

    private fun LeaderboardEntity.wrap(): LeaderboardUiModel {
        var snackBar: LeaderboardSnackBar? = null
        val twitchPaymentOptions = this.paymentOptions.filter { it.paymentType == PaymentType.TWITCH }
        if (this.isVip() && twitchPaymentOptions.isNotEmpty() && this.paymentRequired) {
            val availablePaymentOption = this.paymentOptions.firstOrNull { it.isAvailable() }
            if (availablePaymentOption != null) {
                snackBar = LeaderboardSnackBar(
                    // TODO Update with new color tokens
                    backgroundColor = 0xFF98A0A8,
                    iconRes = null,
                    text = R.string.vip_unsupported,
                    bits = availablePaymentOption.cost
                )
            } else {
                snackBar = LeaderboardSnackBar(
                    // TODO Update with new color tokens
                    backgroundColor = 0xFFF7A600,
                    iconRes = R.drawable.sportbuff_ic_leaderboard_locked,
                    text = R.string.vip_unavailable,
                    bits = null
                )
            }
        }
        return LeaderboardUiModel(this, snackBar)
    }
}
