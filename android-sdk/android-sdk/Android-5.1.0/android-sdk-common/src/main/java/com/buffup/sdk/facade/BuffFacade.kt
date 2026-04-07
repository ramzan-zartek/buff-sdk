package com.buffup.sdk.facade

import com.buffup.sdk.StreamManager
import com.buffup.sdk.UiManager
import com.buffup.sdk.common.stream.StreamInitialData
import com.buffup.sdk.common.stream.StreamRepository
import com.buffup.sdk.models.stream.StreamResultListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

internal class BuffFacade(
    private val streamRepository: StreamRepository,
    job: Job
) : UiManager, StreamManager {

    private val _generalEvents = MutableSharedFlow<GeneralEvent>()
    internal val generalEvents: SharedFlow<GeneralEvent>
        get() = _generalEvents

    private val _buffEvents = MutableSharedFlow<BuffEvent>()
    internal val buffEvents: SharedFlow<BuffEvent>
        get() = _buffEvents

    private val _chatEvents = MutableSharedFlow<ChatEvent>()
    internal val chatEvents: SharedFlow<ChatEvent>
        get() = _chatEvents

    private var coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO + job)

    override var onBuffUiVisible: (() -> Unit)? = null
    override var onBuffUiHidden: (() -> Unit)? = null

    init {
        coroutineScope.launch {
            streamRepository.streamDetachedFlow.collect {
                onBuffUiHidden?.invoke()
                _generalEvents.emit(GeneralEvent.StreamEndedEvent)
            }
        }
    }

    override fun enableUI() {
        postGeneralEvent(GeneralEvent.EnableEvent(true))
    }

    override fun disableUI() {
        postGeneralEvent(GeneralEvent.EnableEvent(false))
    }

    override fun showUI() {
        postGeneralEvent(GeneralEvent.ShowEvent(true))
        onBuffUiVisible?.invoke()
    }

    override fun hideUI() {
        postGeneralEvent(GeneralEvent.ShowEvent(false))
        onBuffUiHidden?.invoke()
    }

    override fun start(streamId: String?, externalId: String?, listener: StreamResultListener) {
        coroutineScope.launch {
            handleStartStreamResult(streamRepository.startStream(streamId, externalId, false, null), listener)
        }
    }

    override fun startWithQrContent(qrContent: String, listener: StreamResultListener) {
        coroutineScope.launch {
            handleStartStreamResult(streamRepository.startStreamWithQrCode(qrContent), listener)
        }
    }

    override fun update(streamId: String?, externalId: String?, listener: StreamResultListener) {
        coroutineScope.launch {
            handleStartStreamResult(streamRepository.updateStream(streamId, externalId), listener)
        }
    }

    private fun handleStartStreamResult(result: Result<StreamInitialData>, listener: StreamResultListener) {
        result.onSuccess {
            listener.onSuccess(it.streamSummary)
            postGeneralEvent(GeneralEvent.StreamStartedEvent(it))
            streamRepository.heartbeat(it.streamSummary.id)
            onBuffUiVisible?.invoke()
        }.onFailure {
            listener.onError(it)
        }
    }

    override fun snoozeBuffs(snooze: Boolean) {
        postBuffEvent(BuffEvent.SnoozeBuffsEvent(snooze))
    }

    override fun provideSync(timeStamp: Long) {
        postBuffEvent(BuffEvent.ProvideSyncEvent(timeStamp))
    }

    override fun showQR(duration: Int) {
        postBuffEvent(BuffEvent.ShowQrEvent(duration))
    }

    override fun setBuffSoundVolume(volume: Int) {
        val min = 0
        val max = 5
        if (volume < min || volume > max) {
            throw java.lang.IllegalArgumentException("Volume value must be in [0,5] range")
        }
        postBuffEvent(BuffEvent.SetBuffSoundVolumeEvent(volume))
    }

    private fun <T> postEvent(event: T, flow: MutableSharedFlow<T>) {
        coroutineScope.launch {
            flow.emit(event)
        }
    }

    private fun postGeneralEvent(event: GeneralEvent) {
        postEvent(event, _generalEvents)
    }

    private fun postBuffEvent(event: BuffEvent) {
        postEvent(event, _buffEvents)
    }

    private fun postChatEvent(event: ChatEvent) {
        postEvent(event, _chatEvents)
    }

    fun cleanUp() {
        streamRepository.release()
        postEvent(GeneralEvent.StreamEndedEvent, _generalEvents)
    }

    fun showChat(show: Boolean) {
        postChatEvent(ChatEvent.ShowChat(show))
    }
}