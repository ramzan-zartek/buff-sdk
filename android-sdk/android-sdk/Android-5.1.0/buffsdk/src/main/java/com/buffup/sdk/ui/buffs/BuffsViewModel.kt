package com.buffup.sdk.ui.buffs

import android.content.Context
import androidx.lifecycle.LiveData
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.QrUtils
import com.buffup.sdk.common.UriUtils
import com.buffup.sdk.common.UriUtils.openLinksExternally
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.extensions.isAnnouncement
import com.buffup.sdk.common.extensions.isQuestion
import com.buffup.sdk.data.api.models.util.transform
import com.buffup.sdk.data.api.models.voteable.isGrid
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.data.repositories.buffs.BuffsRepository
import com.buffup.sdk.data.repositories.clientconfig.ClientConfigRepository
import com.buffup.sdk.data.repositories.config.ConfigRepository
import com.buffup.sdk.data.repositories.media.MediaRepository
import com.buffup.sdk.data.repositories.score.ScoreRepository
import com.buffup.sdk.data.repositories.screen.ScreenRepository
import com.buffup.sdk.di.StreamScope
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.buffs.BuffDisplayState
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.BuffType
import com.buffup.sdk.models.buffs.DisplayState
import com.buffup.sdk.ui.base.BaseViewModel
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.buffs.data.shouldShowLiveStats
import com.buffup.sdk.ui.buffs.managers.BuffsAnswerStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsDisplayStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsStateResolver
import com.buffup.sdk.ui.buffs.managers.BuffsTimerStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsTimerStateManagerImpl.Companion.SLIDER_INITIAL_STATE
import com.buffup.sdk.ui.buffs.managers.BuffsTimerStateManagerImpl.Companion.TWO_SECONDS
import com.buffup.sdk.ui.config.onboarding.OnboardingProvider
import com.buffup.sdk.ui.log.BuffLogger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import timber.log.Timber
import java.util.*
import java.util.concurrent.TimeUnit

internal class BuffsViewModel(
    private val streamScope: StreamScope,
    private val buffsRepository: BuffsRepository,
    private val scoreRepository: ScoreRepository,
    private val accountRepository: AccountRepository,
    private val workDispatcher: CoroutineDispatcher,
    private val analytics: Analytics,
    private val mediaRepository: MediaRepository,
    private val screenRepository: ScreenRepository,
    private val clientConfigRepository: ClientConfigRepository,
    private val onboardingProvider: OnboardingProvider,
    private val answerStateManager: BuffsAnswerStateManager,
    private val displayStateManager: BuffsDisplayStateManager,
    private val timerStateManager: BuffsTimerStateManager,
    private val userDataStore: UserDataStore,
    private val configRepository: ConfigRepository
) : BaseViewModel() {

    private var buff: AnyBuffCompiled? = null
    private var _lastShownBuff: AnyBuffCompiled? = null
    private var _lastHiddenBuff: AnyBuffCompiled? = null
    private var selectedRatingId: String? = null
    private var didClickLink = false
    private var welcomeBuffId: String? = null
    private var timeBuffDisplayed: Long = 0
    private var shouldShowLiveStats = false
    private var isLoggedIn: Boolean = false
    private var liveModeEnabled: Boolean = false
    private var answerWasSent: Boolean = false

    private val buffStateResolver = object : BuffsStateResolver {
        override fun showPendingBuff() {
            getBuff()
        }

        override fun hideBuff(
            didTimeOut: Boolean,
            errorCode: Int?,
            sendAnswer: Boolean,
            votedInSeconds: Int
        ) {
            closeBuff(false, didTimeOut, errorCode, sendAnswer, votedInSeconds)
        }

        override fun sendAnswer() {
            sendSelectedAnswer()
        }

        override fun displayLiveStats() {
            if (!shouldShowLiveStats) {
                return
            }
            buff?.let { currentBuff ->
                viewModelScope.launch {
                    val result = buffsRepository.getLiveStatsOfVoteable(
                        gameId = streamScope.gameId,
                        voteableId = currentBuff.metadata.buffId
                    )
                    if (result is DataResult.Success) {
                        answerStateManager.showLiveAnswers(result.data)
                    }
                }
            }
        }

        override fun showBuff(buff: AnyBuffCompiled) {
            answerStateManager.onBuffShow(buff)
            displayStateManager.onBuffShow(buff)
            this@BuffsViewModel._lastShownBuff = buff
            timeBuffDisplayed = System.currentTimeMillis()
        }
    }

    private val buffDisplayState: LiveData<BuffDisplayState> = displayStateManager.buffDisplayState
    val displayState: LiveData<DisplayState> = displayStateManager.displayState
    val showQrState = timerStateManager.showQrState
    val timerValue: LiveData<Pair<Int, Int>> = timerStateManager.timerValue

    fun init(
        isVod: Boolean,
        startTimestamp: Long?,
        screenId: String?
    ) {
        timerStateManager.setResolver(buffStateResolver)
        viewModelScope.launch {
            displayStateManager.resetBuffState()
            buffsRepository.setNewBuffListener { onNewBuff() }
            buffsRepository.init(isVod, startTimestamp, screenId)
        }
        getInitialBuff()
        viewModelScope.launch {
            getUserProfile()
        }
        viewModelScope.launch {
            buffsRepository.observeUserSettings()
        }
        viewModelScope.launch {
            buffsRepository.observeStreamConfig()
        }
        viewModelScope.launch {
            mediaRepository.observeUserSettings()
        }
        viewModelScope.launch {
            mediaRepository.observeMediaConfig()
        }
        viewModelScope.launch {
            timerStateManager.sliderAnswerTimer
                .filter {
                    it != SLIDER_INITIAL_STATE
                }
                .debounce(TWO_SECONDS)
                .collect {
                    selectedRatingId?.let {
                        selectAnswer(it, false)
                        selectedRatingId = null
                    }
                }
        }
        viewModelScope.launch {
            userDataStore.loadUserData().catch { ex ->
                Timber.e(ex)
            }.collect { user ->
                isLoggedIn = user.account != null
            }
        }
        if (BuffSdk.isTvMode && BuffSdk.qrCodeTime > 0) {
            viewModelScope.launch {
                val result = screenRepository.getScreenData(streamScope.streamId)
                if (result is DataResult.Success) {
                    observeTvConfigForUrl(result.data.screenId)
                }
            }
        }
        viewModelScope.launch {
            clientConfigRepository.getStore().loadSdkConfig().collect { sdkConfig ->
                sdkConfig?.let {
                    openLinksExternally = it.externalLinks
                }
            }
        }
        viewModelScope.launch {
            configRepository.getStore().loadStreamConfig().catch { ex ->
                Timber.e(ex)
            }.collect { streamConfig ->
                liveModeEnabled = streamConfig?.config?.useLiveVoting ?: false
                answerStateManager.liveModeEnabled = liveModeEnabled
                timerStateManager.liveModeEnabled = liveModeEnabled
            }
        }
    }

    private suspend fun observeTvConfigForUrl(screenId: String?) {
        clientConfigRepository.getStore().loadTvConfig().collect {
            it?.let { tvConfig ->
                val bitmap = withContext(Dispatchers.Default) {
                    QrUtils.generateQrFromScreenId(
                        tvConfig.url,
                        screenId,
                        BuffSdk.getClientScope().account
                    )
                }
                timerStateManager.setQrData(
                    bitmap,
                    tvConfig.taglines.get(Locale.getDefault().language) ?: emptyList()
                )
            }
        }
    }

    fun getInitialBuff() {
        viewModelScope.launch {
            if (onboardingProvider.checkIfUserNeedsOnboarding(
                    userId = buffsRepository.getUserId(),
                    streamId = streamScope.streamId
                )
            ) {
                getBuff()
                onboardingProvider.getWelcomeBuff().catch { ex ->
                    Timber.e(ex)
                }.collect { welcomeBuff ->
                    if (welcomeBuff != null) {
                        kotlin.runCatching {
                            welcomeBuff.transform(
                                gameId = streamScope.gameId,
                            )
                        }.onSuccess { buff ->
                            showBuff(buff, welcomeBuff.welcomeBuffId)
                        }.onFailure { ex ->
                            Timber.e(ex)
                        }
                    } else {
                        performOnboarding()
                    }
                }
            }
        }
    }

    private suspend fun getUserProfile() {
        withContext(workDispatcher) {
            accountRepository.requestAccount(force = false)
        }
    }

    override fun onCleared() {
        timerStateManager.onCleared()
        mediaRepository.release()
        buffsRepository.release()
        super.onCleared()
    }

    fun closeBuff(
        byUser: Boolean = false,
        didTimeout: Boolean = false,
        errorCode: Int? = null,
        sendAnswer: Boolean = true,
        votedInSeconds: Int = -1
    ) {
        BuffLogger.log("Closing buff $byUser $didTimeout $errorCode $sendAnswer $votedInSeconds")
        selectedRatingId?.let { selectAnswer(it) }
        selectedRatingId = null
        trackVoteable(byUser, errorCode, votedInSeconds)
        _lastHiddenBuff = _lastShownBuff
        displayStateManager.onBuffClosed(byUser)
        timerStateManager.onBuffClosed(byUser)
        if (welcomeBuffId != null) {
            performOnboarding()
        } else if (sendAnswer) {
            sendSelectedAnswer()
        }
        clearCurrentData()
        timerStateManager.startCloseTimer()
    }

    private fun trackVoteable(
        byUser: Boolean = false,
        errorCode: Int? = null,
        votedInSeconds: Int
    ) {
        buff?.let { buff ->
            val buffVisibleTime =
                TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - timeBuffDisplayed)
            if (buff.isQuestion()) {
                analytics.trackBuff(
                    buff,
                    answerStateManager.selectedAnswer == null && !byUser,
                    byUser,
                    buffVisibleTime,
                    errorCode,
                    isLoggedIn,
                    votedInSeconds
                )
            } else if (buff.isAnnouncement()) {
                analytics.trackAnnouncement(buff, byUser, didClickLink, buffVisibleTime)
            }
        }
    }

    private fun performOnboarding() {
        viewModelScope.launch {
            onboardingProvider.performOnboard(
                streamId = streamScope.streamId,
                userId = buffsRepository.getUserId(),
                welcomeBuffId = welcomeBuffId,
            )
        }
    }

    fun selectAnswer(answerId: String, startTimer: Boolean = true) {
        answerStateManager.selectAnswer(answerId, startTimer, buff?.attributes?.layout?.isGrid() == true)
    }

    fun selectRating(answerId: String) {
        selectAnswer(answerId)
    }

    fun selectSliderAnswer(answerId: String) {
        timerStateManager.onSliderAnswerSelected(answerId)
        selectedRatingId = answerId
    }

    fun setVideoProgress(time: Long) {
        buffsRepository.setVideoProgress(time)
    }

    fun setTimeSync(time: Long) {
        buffsRepository.setTimeSync(time)
    }

    private fun getBuff() {
        showBuff(buffsRepository.getBuff())
    }

    @Suppress("ComplexCondition")
    private fun showBuff(buff: AnyBuffCompiled?, welcomeBuffId: String? = null) {
        if ((buff == null) ||
            (buff.metadata.buffStatus == BuffStatus.EXPIRED_REPORT &&
                    (buff.metadata.buffType == BuffType.QUIZ || buff.metadata.buffType == BuffType.POPULAR_VOTE))
        ) {
            displayStateManager.resetBuffState()
            BuffLogger.log("Cant show buff $buff ${buff?.metadata?.buffStatus} ${buff?.metadata?.buffType}")
            return
        }
        BuffLogger.log("Showing buff...")
        didClickLink = false
        this.welcomeBuffId = welcomeBuffId
        playMedia()
        displayStateManager.onBuffCreate()
        this.buff = buff
        shouldShowLiveStats = liveModeEnabled && buff.shouldShowLiveStats()
        viewModelScope.launch {
            timerStateManager.startBuffTimer(buff)
            if (BuffSdk.isTvMode) {
                buffsRepository.forwardBuff(buff)
            }
        }
    }

    fun playMedia() {
        mediaRepository.play()
    }

    private fun onNewBuff() = buffDisplayState.value.let {
        BuffLogger.log("Handling buff display state: $it")
        when (it) {
            BuffDisplayState.READY -> getBuff()
            BuffDisplayState.DISPLAYING -> displayStateManager.onBuffEnqueue()
            BuffDisplayState.DISPLAYING_WITH_QUEUE -> Unit // Do nothing
            else -> Unit
        }
    }

    private fun sendSelectedAnswer() {
        if (!answerWasSent) {
            buff?.let { buff ->
                answerStateManager.selectedAnswer?.let { answer ->
                    viewModelScope.launch(workDispatcher) {
                        if (buff.metadata.isWelcomeBuff) {
                            withContext(Dispatchers.Main) {
                                updateBonusPoints(null)
                            }
                        } else {
                            val result = buffsRepository.sendAnswer(
                                buff.metadata,
                                answer.content.answerId,
                                timeBuffDisplayed + TWO_SECONDS
                            )

                            result.fold(
                                onSuccess = {
                                    answerWasSent = true
                                    val config = configRepository.getStreamConfig().getOrNull()
                                    withContext(Dispatchers.Main) {
                                        updateBonusPoints(
                                            if (config?.config?.allowGamePoints == true) {
                                                it.vote.bonusPoints
                                            } else {
                                                null
                                            }
                                        )
                                        timerStateManager.startLiveStatsTimer()
                                    }
                                },
                                onFailure = {
                                    val errorCode = (it as? HttpException)?.code()
                                    withContext(Dispatchers.Main) {
                                        updateBonusPoints(null, errorCode)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun updateBonusPoints(bonusPoints: Int?, errorCode: Int? = null) {
        displayStateManager.onBonusPointsReceived(bonusPoints)
        timerStateManager.startIdleTimer(errorCode)
    }

    private fun clearCurrentData() {
        buff = null
        answerWasSent = false
        answerStateManager.clearAnswerData()
    }

    fun announcementClicked(url: String, context: Context) {
        didClickLink = true
        UriUtils.openWebsiteUrl(context, url)
    }

    fun showQr(duration: Int) {
        timerStateManager.startQrDisplayTimer(duration)
    }
}
