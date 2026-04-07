package com.buffup.sdk.data.repositories.buffs

import com.amplitude.api.Amplitude
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.extensions.isLive
import com.buffup.sdk.common.extensions.showAt
import com.buffup.sdk.common.extensions.showVodAt
import com.buffup.sdk.common.extensions.unsafeCastIfNotNull
import com.buffup.sdk.data.SocketListener
import com.buffup.sdk.data.api.models.buff.BuffResponse
import com.buffup.sdk.data.api.models.buff.BuffVodListResponse
import com.buffup.sdk.data.api.models.buff.BuffVodVoteablesListResponse
import com.buffup.sdk.data.api.models.buff.generateVodBuffs
import com.buffup.sdk.data.api.models.socket.*
import com.buffup.sdk.data.api.models.stream.StreamSummaryResponse
import com.buffup.sdk.data.api.models.util.asBuffStatus
import com.buffup.sdk.data.api.models.util.transform
import com.buffup.sdk.data.api.models.voteable.*
import com.buffup.sdk.data.api.services.BuffService
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.config.ConfigDataStore
import com.buffup.sdk.data.repositories.screen.ScreenRepository
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.buffs.BuffMetadata
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.BuffVod
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.ISODateTimeFormat
import org.json.JSONObject
import org.koin.core.component.KoinComponent
import timber.log.Timber
import java.util.concurrent.TimeUnit

internal interface BuffsRepository {

    fun init(isVod: Boolean, startTimestamp: Long?, screenId: String?)

    suspend fun observeUserSettings()

    suspend fun observeStreamConfig()

    fun getBuff(): AnyBuffCompiled?

    fun setNewBuffListener(onNewBuff: () -> Unit)

    fun setMissedBuffsListener(onMissedBuff: (count: Int) -> Unit)

    suspend fun sendAnswer(
        buffMetadata: BuffMetadata,
        answerId: String,
        timeBuffDisplayed: Long
    ): Result<VoteResponseWrapper>

    fun snooze()

    fun unSnooze()

    fun setVideoProgress(millis: Long)

    fun setTimeSync(millis: Long)

    fun syncTime(millis: Long)

    suspend fun getStreamSummary(): DataResult<StreamSummaryResponse>

    fun release()

    fun getUserId(): String?

    fun newBuffNotification(): StateFlow<AnyBuffCompiled?>

    suspend fun forwardBuff(buff: AnyBuffCompiled)

    suspend fun getLiveStatsOfVoteable(
        gameId: String,
        voteableId: String
    ): DataResult<VoteableEngagementResponse>
}

internal class BuffsRepositoryImpl(
    private val socketChannelManager: ChannelManager,
    private val gson: Gson,
    private val workDispatcher: CoroutineDispatcher,
    defaultPreferredLanguage: Language,
    private val buffService: BuffService,
    private val streamId: String,
    private val gameId: String,
    private val analytics: Analytics,
    private val accountRepository: AccountRepository,
    private val settingsDataStore: SettingsDataStore,
    private val configDataStore: ConfigDataStore,
    private val tvBuffsDataStore: TvBuffsDataStore,
    private val screenRepository: ScreenRepository,
    private val clientName: String
) : BuffsRepository, KoinComponent {

    private val pubNubListener: SocketListener by lazy { createCallback() }
    private var buffsList = mutableListOf<AnyBuffCompiled>()
    private val missedBuffsList = mutableListOf<AnyBuffCompiled>()
    private var newBuffToDisplayNotification: (() -> Unit)? = null
    private var missedBuffsNotification: ((count: Int) -> Unit)? = null
    private var muted = false
    private var missedBuffs = 0
    private var buffsReceived = 0
    private var snoozeTimeActivated: Long = 0
    private var buffVodEmitter: BuffVodEmitter? = null
    private var buffLiveEmitter: BuffLiveEmitter? = null
    private var isVod: Boolean = false
    private var userPreferredLanguage: Language = defaultPreferredLanguage
    private var resolveVotableAfter: Int = TIME_TO_SHOW
    private var isTimeSyncEnabled: Boolean = false

    private val _newBuffNotificationState = MutableStateFlow<AnyBuffCompiled?>(null)

    override fun init(
        isVod: Boolean,
        startTimestamp: Long?,
        screenId: String?
    ) {
        this.isVod = isVod
        if (screenId == null) {
            socketChannelManager.subscribe(pubNubListener)
            socketChannelManager.subscribeChannel("broadcaster.${clientName.lowercase()}.streams.$streamId.announce-winners", pubNubListener)
        } else {
            socketChannelManager.addChannelSubscription("broadcaster.${clientName.lowercase()}.screens.$screenId", pubNubListener)
        }
        if (isVod) setVodEmitter(startTimestamp)
    }

    override suspend fun observeUserSettings() {
        settingsDataStore.loadUserSettings().catch { ex ->
            Timber.e(ex)
        }.collect { userSettings ->
            userPreferredLanguage = userSettings?.language ?: userPreferredLanguage
            if (userSettings?.isSnoozed == true) snooze() else unSnooze()
        }
    }

    override suspend fun observeStreamConfig() {
        configDataStore.loadStreamConfig().catch { ex ->
            Timber.e(ex)
        }.collect { streamConfig ->
            resolveVotableAfter = streamConfig?.config?.resolveVotableAfter ?: resolveVotableAfter
            isTimeSyncEnabled = streamConfig?.config?.timeSync ?: false
        }
    }

    override fun getBuff(): AnyBuffCompiled? {
        reorganizeBuffsList()
        if (isBuffPending()) {
            return buffsList.removeAt(0)
        }
        if (buffsList.isNotEmpty()) {
            buffsList.removeAt(0)
        }
        return null
    }

    override fun setNewBuffListener(onNewBuff: () -> Unit) {
        this.newBuffToDisplayNotification = onNewBuff
    }

    override fun setMissedBuffsListener(onMissedBuff: (count: Int) -> Unit) {
        this.missedBuffsNotification = onMissedBuff
    }

    override suspend fun getStreamSummary(): DataResult<StreamSummaryResponse> =
        try {
            val response = buffService.getStreamSummary(streamId)
            DataResult.Success(response.data)
        } catch (error: Throwable) {
            Timber.e(error, "Stream summary error")
            DataResult.Failure(error)
        }

    override fun release() {
        buffLiveEmitter = null
        socketChannelManager.removeAllSubscriptions()
    }

    override fun getUserId(): String? {
        return accountRepository.getUserId()
    }

    override fun newBuffNotification() = _newBuffNotificationState

    override suspend fun sendAnswer(
        buffMetadata: BuffMetadata,
        answerId: String,
        timeBuffDisplayed: Long
    ): Result<VoteResponseWrapper> {
        val voteResult = GlobalScope.async(workDispatcher) {
            val format = ISODateTimeFormat.dateTime()
            return@async runCatching {
                val voterId = getUserId()
                if (!voterId.isNullOrBlank()) {
                    buffService.castVote(
                        gameId = buffMetadata.gameId,
                        voteableId = buffMetadata.buffId,
                        request = CastVoteRequest(
                            answerId = answerId,
                            voterId = voterId,
                            viewedAt = format.print(timeBuffDisplayed)
                        )
                    )
                } else {
                    Timber.e("Send buff answer error")
                    throw java.lang.Exception("Send buff answer error")
                }
            }
        }
        return voteResult.await()
    }

    override fun snooze() {
        trackMuteEvent()
        missedBuffs = 0
        buffsReceived = 0
        muted = true
        snoozeTimeActivated = System.currentTimeMillis()
        socketChannelManager.pause()
    }

    override suspend fun forwardBuff(buff: AnyBuffCompiled) {
        tvBuffsDataStore.getMessage(buff)?.let { message ->
            screenRepository.getScreenData(streamId).getOrNull()?.let { screenData ->
                socketChannelManager.sendMessageToChannel(
                    "broadcaster.${clientName.lowercase()}.screens.${screenData.screenId}",
                    message
                )
            }
        }
    }

    private fun trackMuteEvent() {
        analytics.track(Analytics.SNOOZE_ACTIVATED)
    }

    private fun trackUnMuteEvent() {
        val secondsSnoozed =
            TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - snoozeTimeActivated)
        snoozeTimeActivated = 0
        Amplitude.getInstance().logEvent(
            Analytics.SNOOZE_DEACTIVATED,
            JSONObject().apply {
                put(Analytics.MISSEDBUFFS, missedBuffs)
                put(Analytics.SNOOZEDTIME, secondsSnoozed)
            }
        )
    }

    override fun unSnooze() {
        // Adding check here because this is triggered from a UserNotification observer
        // which will fire this even when the setting changed was not the Snooze one
        if (snoozeTimeActivated == 0L) return
        trackUnMuteEvent()
        missedBuffs = 0
        buffsReceived = 0
        muted = false
        missedBuffsList.mapTo(buffsList) { it.clone() }
        missedBuffsList.clear()
        newBuffToDisplayNotification?.invoke()
        socketChannelManager.resume()
    }

    override fun setVideoProgress(millis: Long) {
        checkBuffsList()
        if (isVod) buffVodEmitter?.setVideoProgress(millis)
    }

    override fun setTimeSync(millis: Long) {
        syncTime(millis)
    }

    override fun syncTime(millis: Long) {
        if (isTimeSyncEnabled) {
            if (buffLiveEmitter == null) {
                setLiveEmitter(millis)
            } else {
                buffLiveEmitter?.setVideoProgress(millis)
            }
        }
    }

    private fun checkBuffsList() {
        if (isBuffPending()) newBuffToDisplayNotification?.invoke()
    }

    private fun reorganizeBuffsList() {
        val now = DateTime.now(DateTimeZone.UTC)

        buffsList.removeAll { buff ->
            buff.metadata.isVod.not() &&
                    buff.attributes.closesAt != null && when (buff.metadata.buffStatus) {
                BuffStatus.QUESTION -> buff.isLive(now)
                else -> false
            }
        }
        buffsList = buffsList.toMutableList()
    }

    private fun CoroutineScope.getBuffAsync(
        pubNubEvent: SocketEvent,
        gameId: String,
        buffId: String,
    ): Deferred<BuffResponse?> = async {
        try {
            BuffLogger.log("Getting buff async: $buffId $pubNubEvent")
            return@async when (pubNubEvent) {
                SocketEvent.UNSPECIFIED -> {
                    null
                }
                SocketEvent.ANNOUNCEMENT_OPEN -> {
                    buffService.getAnnouncement(
                        gameId = gameId,
                        announcementId = buffId,
                    ).data
                }
                else -> {
                    buffService.getVoteable(
                        gameId = gameId,
                        voteableId = buffId,
                    ).data
                }
            }
        } catch (ex: Exception) {
            BuffLogger.log("Getting buff async error: ${ex.stackTraceToString()}")
            return@async null
        }
    }

    override suspend fun getLiveStatsOfVoteable(
        gameId: String,
        voteableId: String
    ): DataResult<VoteableEngagementResponse> {
        return try {
            val response = buffService.getVoteableEngagementStats(
                gameId = gameId,
                voteableId = voteableId
            )
            DataResult.Success(response.engagement)
        } catch (error: Throwable) {
            DataResult.Failure(error)
        }
    }

    private fun CoroutineScope.getVoteableEngagementStatsAsync(
        buffStatus: BuffStatus?,
        gameId: String,
        voteableId: String,
    ): Deferred<VoteableEngagementResponse?> = async {
        when (buffStatus) {
            BuffStatus.EXPIRED_REPORT, BuffStatus.ANSWER_REPORT -> try {
                return@async buffService.getVoteableEngagementStats(
                    gameId = gameId,
                    voteableId = voteableId,
                ).engagement
            } catch (ex: Exception) {
                Timber.e(ex)
                return@async null
            }
            BuffStatus.QUESTION,
            BuffStatus.ANNOUNCEMENT,
            BuffStatus.STREAM_WINNER_ANNOUNCEMENT,
            null,
            -> return@async null
        }
    }

    private fun CoroutineScope.getVoteAsync(
        vote: VoteResponse? = null,
        buffStatus: BuffStatus?,
        gameId: String,
        voteableId: String,
        voterId: String?,
    ): Deferred<VoteResponse?> = async {
        return@async vote ?: if (voterId.isNullOrBlank()) null else when (buffStatus) {
            BuffStatus.EXPIRED_REPORT, BuffStatus.ANSWER_REPORT ->
                try {
                    return@async buffService.getVote(
                        gameId = gameId,
                        voteableId = voteableId,
                        voterId = voterId,
                    ).vote
                } catch (ex: Exception) {
                    Timber.e(ex)
                    return@async null
                }
            BuffStatus.QUESTION,
            BuffStatus.ANNOUNCEMENT,
            BuffStatus.STREAM_WINNER_ANNOUNCEMENT,
            null,
            -> return@async null
        }
    }

    private fun createCallback() = object : SocketListener(gson) {

        override fun message(socketMessage: SocketMessage, data: ByteArray) {
            if (BuffSdk.isTvMode) {
                tvBuffsDataStore.storeMessage(socketMessage, data)
            }
            when (socketMessage) {
                is SocketMessage.Announcement -> onBuffPubNub(socketMessage.buff)
                is SocketMessage.Voteable -> onBuffPubNub(socketMessage.buff)
                is SocketMessage.StreamWinner -> {
                    val receivedData = socketMessage.pubNub
                    val buffSocket = BuffSocket(
                        eventId = receivedData.eventId,
                        eventName = receivedData.eventName,
                        eventAt = receivedData.eventAt,
                        body = SocketPayloadStreamWinner(
                            gameId = gameId,
                            leaderboardId = receivedData.body.leaderboardId
                        )
                    )
                    onStreamWinnerPubnub(buffSocket)
                }
                else -> {}
            }
        }

        private fun onBuffPubNub(buffPubNub: BuffSocket<out SocketPayload>) {
            if (!shouldBeProceeded(buffPubNub)) {
                BuffLogger.log("Buff data should not proceed")
                return
            }
            BuffLogger.log("Getting buff data...")
            GlobalScope.launch(Dispatchers.Main) {
                kotlin.runCatching {
                    val responses = listOf(
                        getBuffAsync(
                            pubNubEvent = buffPubNub.eventName,
                            gameId = buffPubNub.body.gameId,
                            buffId = buffPubNub.body.buffId,
                        ),
                        getVoteableEngagementStatsAsync(
                            buffStatus = buffPubNub.eventName.asBuffStatus,
                            gameId = buffPubNub.body.gameId,
                            voteableId = buffPubNub.body.buffId,
                        ),
                        getVoteAsync(
                            buffStatus = buffPubNub.eventName.asBuffStatus,
                            gameId = buffPubNub.body.gameId,
                            voteableId = buffPubNub.body.buffId,
                            voterId = getUserId(),
                        ),
                    ).awaitAll()
                    BuffLogger.log("Buff data received")
                    val buffResponse: BuffResponse? = responses[0].unsafeCastIfNotNull()
                    val voteableEngagementResponse =
                        responses[1].unsafeCastIfNotNull<VoteableEngagementResponse>()
                    val voteResponse = responses[2].unsafeCastIfNotNull<VoteResponse>()
                    val buffCompiled = buffResponse?.transform(
                        buffStatus = buffPubNub.eventName.asBuffStatus,
                        engagement = voteableEngagementResponse,
                        vote = voteResponse,
                        isVod = false,
                    )
                    buffCompiled?.let { buff ->
                        if (buff.metadata.buffStatus == BuffStatus.QUESTION) buffsReceived++
                        handleNewBuff(buff)
                    }
                }.onFailure {
                    BuffLogger.log("Fetch of buff data failed: ${it.stackTraceToString()}")
                }
            }
        }
    }

    private fun onStreamWinnerPubnub(pubNub: BuffSocket<SocketPayloadStreamWinner>) {
        GlobalScope.launch(Dispatchers.Main) {
            val buffCompiled = pubNub.transform()
            handleNewBuff(buffCompiled)
        }
    }

    private fun shouldBeProceeded(buffPubNub: BuffSocket<out SocketPayload>): Boolean {
        if (!isBuffInMyLanguage(buffPubNub)) return false
        if (buffPubNub.eventName == SocketEvent.UNSPECIFIED) return false
        return buffPubNub.body.gameId.isNotBlank() && buffPubNub.body.buffId.isNotBlank()
    }

    private fun handleNewBuff(buff: AnyBuffCompiled) {
        BuffLogger.log("Handling new buff...")
        _newBuffNotificationState.value = buff

        when {
            buffLiveEmitter != null -> {
                BuffLogger.log("Emitting buff to live...")
                buffLiveEmitter?.addBuff(buff)
            }
            muted -> {
                BuffLogger.log("Adding missed buff...")
                addMissedBuff(buff)
            }
            else -> {
                BuffLogger.log("Adding to buff list...")
                buffsList.add(buff)
                newBuffToDisplayNotification?.invoke()
            }
        }
    }

    private fun setVodEmitter(startTimestamp: Long?) {
        buffVodEmitter = BuffVodEmitter()
        buffVodEmitter?.setVodBuffListener { vod, voteable ->
            onNewBuffVod(vod = vod, voteable = voteable)
        }
        getVodBuffs(startTimestamp ?: 0)
    }

    private fun setLiveEmitter(startTimestamp: Long) {
        buffLiveEmitter = BuffLiveEmitter()
        buffLiveEmitter?.setBuffListener { buff ->
            if (muted) addMissedBuff(buff)
            else {
                buffsList.add(buff)
                newBuffToDisplayNotification?.invoke()
            }
        }
        buffLiveEmitter?.setVideoProgress(startTimestamp)
    }

    private fun onNewBuffVod(vod: BuffVod, voteable: BuffResponse) {
        fetchBuffVodStats(vod, voteable)
    }

    private fun getVodBuffs(startTimestamp: Long) {
        GlobalScope.launch(workDispatcher) {
            kotlin.runCatching {
                val vodId = async {
                    try {
                        return@async buffService.getVodId(
                            streamId = "\"stream_id:$streamId\"",
                        )
                    } catch (ex: Exception) {
                        Timber.e(ex)
                        return@async null
                    }
                }.await()

                val vodData = vodId.unsafeCastIfNotNull<BuffVodListResponse>()?.vodData?.first()
                    ?: return@launch

                val responses = listOf(
                    async {
                        try {
                            return@async buffService.getVodVoteables(
                                vodId = vodData.vodId,
                                visible = "\"visible:true\"",
                            )
                        } catch (ex: Exception) {
                            Timber.e(ex)
                            return@async null
                        }
                    },
                    async {
                        try {
                            val voterId = getUserId()
                            return@async if (voterId.isNullOrBlank()) null
                            else buffService.getGameVotes(
                                gameId = gameId,
                                voterId = voterId,
                            )
                        } catch (ex: Exception) {
                            Timber.e(ex)
                            return@async null
                        }
                    },
                ).awaitAll()
                val buffsList = listOfNotNull(
                    responses[0].unsafeCastIfNotNull<BuffVodVoteablesListResponse>()?.voteables,
                ).flatten()
                val userVotes = responses[1].unsafeCastIfNotNull<VotesResponseWrapper>()?.votes
                val userVotesMap = userVotes?.associateBy { it.voteableID } ?: emptyMap()
                val vodBuffsList: List<BuffVod> = buffsList.flatMap { buff ->
                    buff.generateVodBuffs(
                        vote = userVotesMap[buff.buffId],
                    )
                }
                buffsList.map { voteable ->
                    voteable.gameId = gameId
                }
                val vodBuffsMap = buffsList.associateBy { it.buffId }
                buffVodEmitter?.addData(vodBuffsList, vodBuffsMap)
            }.onFailure {
                Timber.e(it, "Error while fetching VOD buffs")
            }
        }
    }

    private fun fetchBuffVodStats(vod: BuffVod, buffResponse: BuffResponse) {
        if (!isBuffInMyLanguage(buffResponse)) return

        GlobalScope.launch(Dispatchers.Main) {
            kotlin.runCatching {
                val responses = listOfNotNull(
                    getVoteableEngagementStatsAsync(
                        buffStatus = vod.status,
                        gameId = buffResponse.gameId,
                        voteableId = buffResponse.buffId,
                    ),
                    getVoteAsync(
                        vote = vod.vote,
                        buffStatus = vod.status,
                        gameId = buffResponse.gameId,
                        voteableId = buffResponse.buffId,
                        voterId = getUserId(),
                    ),
                ).awaitAll()
                val voteableEngagementResponse =
                    responses[0].unsafeCastIfNotNull<VoteableEngagementResponse>()
                val voteResponse = responses[1].unsafeCastIfNotNull<VoteResponse>()
                val buffCompiled = buffResponse.transform(
                    buffStatus = vod.status,
                    engagement = voteableEngagementResponse,
                    vote = voteResponse,
                    isVod = true,
                )
                buffCompiled?.let { buff ->
                    if (buff.metadata.buffStatus == BuffStatus.QUESTION) buffsReceived++
                    handleNewBuff(buff)
                }
            }.onFailure {
                Timber.e(it, "Error while fetching buff stats")
            }
        }
    }

    private fun addMissedBuff(buff: AnyBuffCompiled) {
        if (buff.metadata.buffStatus == BuffStatus.QUESTION) {
            missedBuffs++
            missedBuffsList.add(buff)
            missedBuffsNotification?.invoke(missedBuffs)
        } else {
            BuffLogger.log("Buffs snoozed, received buff type: ${buff.metadata.buffStatus} will not be shown")
        }
    }

    private fun isBuffInMyLanguage(pubNub: BuffSocket<out SocketPayload>): Boolean {
        return pubNub.body.localisations.contains(userPreferredLanguage)
    }

    private fun isBuffInMyLanguage(buffResponse: BuffResponse): Boolean {
        return buffResponse.localisations.contains(userPreferredLanguage)
    }

    private fun isBuffPending(): Boolean {
        return buffsList.isNotEmpty() &&
                ((isVod && buffsList[0].showVodAt() != null) ||
                        (!isVod && buffsList[0].showAt()?.millis != null))
    }

    companion object {
        private const val FIVE_SECONDS = 5
        private const val TIME_TO_SHOW = FIVE_SECONDS
    }
}
