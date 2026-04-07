package com.buffup.sdk.common.stream

import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.EventParam
import com.buffup.sdk.common.extensions.deleteScope
import com.buffup.sdk.common.extensions.getOrCreateStreamScope
import com.buffup.sdk.common.extensions.injectStreamScoped
import com.buffup.sdk.common.extensions.isVOD
import com.buffup.sdk.common.heartbeat.HeartbeatWorker
import com.buffup.sdk.data.SimpleSubscriptionEventListener
import com.buffup.sdk.data.api.models.socket.ProviderUpdateSocketMessage
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.config.ConfigRepository
import com.buffup.sdk.data.repositories.resources.ResourcesRepository
import com.buffup.sdk.data.repositories.screen.ScreenRepository
import com.buffup.sdk.data.repositories.stream.StreamProvider
import com.buffup.sdk.data.repositories.themes.ThemesRepository
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.stream.StreamListResultListener
import com.buffup.sdk.models.stream.StreamResultListener
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.stream.StreamSummaryList
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import io.github.centrifugal.centrifuge.Client
import io.github.centrifugal.centrifuge.SubscribedEvent
import io.github.centrifugal.centrifuge.Subscription
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.koin.core.component.inject
import timber.log.Timber
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

sealed class StreamException : Throwable() {

    object StreamNotFoundException : StreamException()

    object StreamFetchException : StreamException()
}

internal interface StreamRepository {

    suspend fun startStream(
        streamId: String? = null,
        externalId: String? = null,
        isSecondScreen: Boolean,
        qrContent: String?
    ): Result<StreamInitialData>

    suspend fun startStreamWithQrCode(
        qrCode: String
    ): Result<StreamInitialData>

    suspend fun updateStream(
        streamId: String? = null,
        providerId: String? = null
    ): Result<StreamInitialData>

    fun release()

    fun heartbeat(streamId: String)

    val streamDetachedFlow: SharedFlow<Unit>
}

internal class StreamRepositoryImpl(
    private val streamProvider: StreamProvider,
    private val authRepository: AuthRepository,
    private val screenRepository: ScreenRepository,
    sdkSupervisorJob: Job,
    private val analytics: Analytics,
    private val socketClient: Client,
    private val clientName: String,
    private val gson: Gson,
    private val streamQrParser: StreamQrParser,
    private val heartbeatWorker: HeartbeatWorker
) : StreamRepository, BuffKoinComponent {

    private val sdkCoroutineScope = CoroutineScope(Dispatchers.IO + sdkSupervisorJob)

    private var streamSummary: StreamSummary? = null
    private val socketSubscriptions: MutableList<Subscription> = mutableListOf()
    private var isSecondScreen = false

    private val _streamDetachedFlow = MutableSharedFlow<Unit>()
    override val streamDetachedFlow: SharedFlow<Unit>
        get() = _streamDetachedFlow

    override suspend fun startStream(streamId: String?, externalId: String?, isSecondScreen: Boolean, qrContent: String?): Result<StreamInitialData> {
        return when {
            streamId != null -> initWithStreamId(
                streamId = streamId,
                isSecondScreen = isSecondScreen,
                qrContent = qrContent
            )
            externalId != null -> initWithExternalId(
                externalId = externalId,
                isSecondScreen = isSecondScreen,
                qrContent = qrContent
            )
            else -> {
                Result.failure(java.lang.IllegalArgumentException())
            }
        }
    }

    override suspend fun updateStream(streamId: String?, externalId: String?): Result<StreamInitialData> {
        _streamDetachedFlow.emit(Unit)
        cleanUp()
        return startStream(streamId, externalId, streamSummary?.isSecondScreen ?: false, null)
    }

    override fun release() {
        cleanUp()
    }

    private suspend fun initWithStreamId(
        streamId: String,
        screenId: String? = null,
        startTimestamp: Long? = null,
        isSecondScreen: Boolean = false,
        qrContent: String? = null
    ): Result<StreamInitialData> {
        return suspendCoroutine { cont ->
            streamProvider.getStream(
                streamId,
                object : StreamResultListener {
                    override fun onError(t: Throwable?) {
                        if (t?.message?.contains(HTTP_NOT_FOUND_CODE.toString()) == true) {
                            cont.resume(Result.failure(StreamException.StreamNotFoundException))
                        } else {
                            cont.resume(Result.failure(StreamException.StreamFetchException))
                        }
                    }

                    override fun onSuccess(data: StreamSummary) {
                        val onSuccess: () -> Unit = {
                            this@StreamRepositoryImpl.isSecondScreen = isSecondScreen
                            val dataWithScreenId = data.copy(
                                screenId = screenId,
                                isSecondScreen = isSecondScreen,
                                qrContent = qrContent
                            )
                            val isVod = data.isVOD()
                            val startTime = if (isVod) data.liveAt else startTimestamp
                            sdkCoroutineScope.launch {
                                cont.resume(Result.success(setupStreamWithId(dataWithScreenId, isVod, startTime)))
                            }
                        }
                        val onFailure = {
                            cont.resume(Result.failure(StreamException.StreamFetchException))
                        }
                        if (BuffSdk.isAnonymousLoginEnabled) {
                            loginAnonymously(onSuccess, onFailure)
                        } else {
                            onSuccess.invoke()
                        }
                    }
                }
            )
        }
    }

    private suspend fun initWithExternalId(
        externalId: String,
        startTimeStamp: Long? = null,
        isSecondScreen: Boolean,
        qrContent: String?
    ): Result<StreamInitialData> {
        return suspendCoroutine { cont ->
            streamProvider.getFilteredStreamList(
                providerId = externalId,
                streamListResultListener = object : StreamListResultListener {
                    override fun onError(t: Throwable?) {
                        cont.resume(Result.failure(StreamException.StreamFetchException))
                        listenToProviderSocket(externalId)
                    }

                    override fun onSuccess(list: StreamSummaryList) {
                        this@StreamRepositoryImpl.isSecondScreen = isSecondScreen
                        listenToProviderSocket(externalId)
                        if (list.data.isNotEmpty()) {
                            val onSuccess: () -> Unit = {
                                val stream = list.data[0].copy(
                                    isSecondScreen = isSecondScreen,
                                    qrContent = qrContent
                                )
                                val isVod = stream.isVOD()
                                val startTime = if (isVod) stream.liveAt else startTimeStamp
                                sdkCoroutineScope.launch {
                                    cont.resume(Result.success(setupStreamWithId(stream, isVod, startTime)))
                                }
                            }
                            val onFailure = {
                                cont.resume(Result.failure(StreamException.StreamFetchException))
                            }
                            if (BuffSdk.isAnonymousLoginEnabled) {
                                loginAnonymously(onSuccess, onFailure)
                            } else {
                                onSuccess.invoke()
                            }
                        } else {
                            cont.resume(Result.failure(StreamException.StreamNotFoundException))
                        }
                    }
                }
            )
        }
    }

    override suspend fun startStreamWithQrCode(qrCode: String): Result<StreamInitialData> {
        return try {
            streamQrParser.parseQrContent(qrCode)?.let {
                when (it) {
                    is StreamQrParser.QrData.ScreenData -> {
                        initWithScreenId(it.screenId, qrCode)
                    }
                    is StreamQrParser.QrData.StreamData -> {
                        startStream(it.streamId, it.providerId, true, qrCode)
                    }
                }
            } ?: Result.failure(StreamException.StreamNotFoundException)
        } catch (ignored: Exception) {
            Result.failure(StreamException.StreamFetchException)
        }
    }

    private suspend fun initWithScreenId(screenId: String, qrContent: String?): Result<StreamInitialData> {
        return when (val result = screenRepository.getScreenDataByScreenId(screenId)) {
            is DataResult.Success -> {
                initWithStreamId(
                    streamId = result.data.streamId,
                    screenId = result.data.screenId,
                    isSecondScreen = true,
                    startTimestamp = null,
                    qrContent = qrContent
                )
            }
            is DataResult.Failure -> {
                Result.failure(StreamException.StreamFetchException)
            }
        }
    }

    private fun loginAnonymously(onSuccess: () -> Unit, onFailure: () -> Unit) {
        sdkCoroutineScope.launch {
            when (authRepository.signInAnonymously()) {
                CompletableDataResult.Success -> {
                    onSuccess.invoke()
                }
                is CompletableDataResult.Failure -> {
                    onFailure.invoke()
                }
            }
        }
    }

    private suspend fun setupStreamWithId(stream: StreamSummary, isVod: Boolean, startTimeStamp: Long?): StreamInitialData {
        initStreamScope(stream)
        val streamConfigRepository: ConfigRepository by injectStreamScoped(stream.id)
        val resourcesRepository: ResourcesRepository by inject()
        val themesRepository: ThemesRepository = getKoin().get()

        val streamConfig = streamConfigRepository.getStreamConfig()
            .getOrNull()
        val theme = streamConfig?.let {
            streamConfig.config.theme?.let { theme ->
                themesRepository.getTheme(theme)
            }
        } ?: ThemeData.Default
        val isUiVisible = if (stream.isSecondScreen.not()) {
            streamConfig?.config?.renderSportBuffUI ?: true
        } else {
            true
        }
        resourcesRepository.fetchStringFile(
            Locale.getDefault().language,
            Locale.getDefault().country
        )
        analytics.setStreamID(stream.id)
        analytics.setClient(BuffSdk.getClientScope().account)
        analytics.track(
            Analytics.STREAM_STARTED,
            EventParam(
                Analytics.STREAMID,
                stream.id
            )
        )
        return StreamInitialData(stream, isVod, startTimeStamp, theme, isUiVisible)
    }

    private fun initStreamScope(stream: StreamSummary) {
        this.streamSummary = stream
        getOrCreateStreamScope(stream)
    }

    private fun listenToProviderSocket(providerId: String) {
        val sub = try {
            socketClient.newSubscription(
                "broadcaster.${clientName.lowercase()}.providers.$providerId",
                object : SimpleSubscriptionEventListener() {

                    override fun onMessageReceived(socketMessage: String, data: ByteArray) {
                        try {
                            val message = gson.fromJson(
                                socketMessage,
                                ProviderUpdateSocketMessage::class.java
                            )
                            handleProviderUpdateMessage(message)
                        } catch (e: Exception) {
                            Timber.e(e)
                        }
                    }

                    override fun onSubscribed(sub: Subscription?, event: SubscribedEvent?) {
                        super.onSubscribed(sub, event)
                        sub?.let(socketSubscriptions::add)
                    }
                })
        } catch (e: Exception) {
            BuffLogger.log(e.stackTraceToString())
            return
        }
        sub.subscribe()
    }

    private fun handleProviderUpdateMessage(message: ProviderUpdateSocketMessage) {
        sdkCoroutineScope.launch {
            if (message.eventName == Constants.Socket.PROVIDER_REMOVED) {
                _streamDetachedFlow.emit(Unit)
                cleanUp()
            } else if (message.eventName == Constants.Socket.PROVIDER_UPDATE) {
                initWithStreamId(
                    streamId = message.providerUpdateSocketPayload.streamId,
                    isSecondScreen = this@StreamRepositoryImpl.isSecondScreen
                )
            }
        }
    }

    override fun heartbeat(streamId: String) {
        heartbeatWorker.start(streamId)
    }

    private fun cleanUp() {
        heartbeatWorker.stop()
        socketSubscriptions.iterator().forEach {
            socketClient.removeSubscription(it)
        }
        streamSummary?.let {
            try {
                deleteScope(it)
            } catch (e: Exception) {
                BuffLogger.log(e.stackTraceToString())
            }
        }
    }

    companion object {
        private const val HTTP_NOT_FOUND_CODE = 404
    }
}