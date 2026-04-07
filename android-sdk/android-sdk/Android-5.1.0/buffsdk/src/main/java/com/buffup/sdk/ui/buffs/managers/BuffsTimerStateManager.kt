package com.buffup.sdk.ui.buffs.managers

import android.graphics.Bitmap
import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.Constants
import com.buffup.sdk.models.buffs.BuffDisplayState
import com.buffup.sdk.ui.buffs.QrUiData
import com.buffup.sdk.ui.buffs.data.AnnouncementBuffCompiled
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.buffs.data.shouldShowLiveStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.component.KoinComponent
import java.util.concurrent.TimeUnit

internal interface BuffsTimerStateManager : BuffsStateManager {

    val timerValue: LiveData<Pair<Int, Int>>
    val sliderAnswerTimer: StateFlow<String>
    val showQrState: LiveData<QrUiData>
    var liveModeEnabled: Boolean

    fun setResolver(resolver: BuffsStateResolver?)
    fun setQuestionTimer(timeToDisplay: Int)
    suspend fun startBuffTimer(buffCompiled: AnyBuffCompiled)
    fun startAnswerTimer(seconds: Long)
    fun startCloseTimer()
    fun startIdleTimer(errorCode: Int?)
    fun startLiveStatsTimer()
    fun onAnswerSelected(isLive: Boolean)
    fun onSliderAnswerSelected(answerId: String)
    fun setQrData(bitmap: Bitmap, taglines: List<String>)
    fun startQrDisplayTimer(time: Int = BuffSdk.qrCodeTime)
}

internal class BuffsTimerStateManagerImpl(
    private val displayStateManager: BuffsDisplayStateManager,
) : BuffsTimerStateManager, KoinComponent {
    private var buffCountDownTimer: CountDownTimer? = null
    private var answerCountDownTimer: CountDownTimer? = null
    private var idleCountDownTimer: CountDownTimer? = null
    private var closeBuffTimer: CountDownTimer? = null
    private var qrDisplayTimer: CountDownTimer? = null
    private var qrIdleTimer: CountDownTimer? = null
    private var liveStatsTimer: CountDownTimer? = null
    private var buffsStateResolver: BuffsStateResolver? = null
    private val _sliderTimer = MutableStateFlow("")
    private val _timerValue = MutableLiveData<Pair<Int, Int>>()
    private val _showQrState = MutableLiveData<QrUiData>()
    internal var didTimeout = false
    private var qrBitmap: Bitmap? = null
    private var taglines: List<String> = emptyList()
    private var shouldShowLiveStats: Boolean = false
    private var liveStatsTimerIsRunning: Boolean = false
    private var answerSelected = false
    private var timerValueWhenUserSelectedAnswer = -1L
    private var timerInitialValue = -1L

    override val sliderAnswerTimer: StateFlow<String> = _sliderTimer
    override val timerValue: LiveData<Pair<Int, Int>> = _timerValue
    override val showQrState: LiveData<QrUiData> = _showQrState
    override var liveModeEnabled: Boolean = false

    override fun onCleared() {
        cancelBuffTimer()
        cancelAnswerTimer()
        cancelCloseTimer()
        cancelIdleTimer()
        cancelQrTimers()
        cancelLiveStatsTimer()
    }

    override fun onBuffClosed(byUser: Boolean) {
        cancelBuffTimer()
        cancelAnswerTimer()
        cancelLiveStatsTimer()
    }

    override fun setResolver(resolver: BuffsStateResolver?) {
        buffsStateResolver = resolver
    }

    override fun setQuestionTimer(timeToDisplay: Int) {
        _timerValue.value = Pair(timeToDisplay, 0)
    }

    override suspend fun startBuffTimer(buffCompiled: AnyBuffCompiled) {
        if (buffCompiled.attributes.showTimer) {
            setQuestionTimer(buffCompiled.timeToDisplay())
            buffsStateResolver?.showBuff(buffCompiled)
            delay(Constants.Animation.progressBarVisibilityDelay(buffCompiled.optionsCount()))
        } else {
            buffsStateResolver?.showBuff(buffCompiled)
        }
        shouldShowLiveStats = liveModeEnabled && buffCompiled.shouldShowLiveStats()
        cancelBuffTimer()
        timerInitialValue = getBuffVisibilityTime(buffCompiled)
        buffCountDownTimer =
            object : CountDownTimer(timerInitialValue, ONE_SECOND) {
                override fun onFinish() {
                    _timerValue.value = Pair(0, 100)
                    if (buffCompiled.attributes.showTimer && buffCompiled !is AnnouncementBuffCompiled) {
                        didTimeout = true
                    }
                    buffsStateResolver?.hideBuff(
                        didTimeout,
                        null,
                        true,
                        timerValueWhenUserSelectedAnswer.toInt()
                    )
                    answerSelected = false
                    timerInitialValue = -1
                    timerValueWhenUserSelectedAnswer = -1
                }

                override fun onTick(millis: Long) {
                    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis)
                    if (buffCompiled.attributes.showTimer && (!answerSelected || shouldShowLiveStats)) {
                        _timerValue.value = Pair(
                            seconds.toInt(),
                            (100 - (seconds.toFloat() / buffCompiled.timeToDisplay()
                                .toFloat() * 100)).toInt()
                        )
                    }
                    if (shouldShowLiveStats && millis <= timerInitialValue / 2 && !liveStatsTimerIsRunning) {
                        startLiveStatsTimer()
                    }
                }
            }.start()
    }

    override fun startAnswerTimer(seconds: Long) {
        if (seconds == 0L) {
            buffsStateResolver?.sendAnswer()
        } else {
            answerCountDownTimer =
                object : CountDownTimer(TimeUnit.SECONDS.toMillis(seconds), ONE_SECOND) {
                    override fun onFinish() {
                        buffsStateResolver?.sendAnswer()
                    }

                    override fun onTick(millisUntilFinished: Long) = Unit
                }.start()
        }
    }

    override fun startIdleTimer(errorCode: Int?) {
        if (!shouldShowLiveStats) {
            idleCountDownTimer = object : CountDownTimer(THREE_SECONDS, ONE_SECOND) {
                override fun onFinish() {
                    buffsStateResolver?.hideBuff(
                        didTimeout,
                        errorCode,
                        false,
                        timerValueWhenUserSelectedAnswer.toInt()
                    )
                }

                override fun onTick(millisUntilFinished: Long) = Unit
            }.start()
        }
    }

    override fun startCloseTimer() {
        didTimeout = false
        answerCountDownTimer = object : CountDownTimer(TWO_SECONDS, ONE_SECOND) {
            override fun onFinish() {
                displayStateManager.buffDisplayState.value.let {
                    if (it == BuffDisplayState.DISPLAYING_WITH_QUEUE) {
                        buffsStateResolver?.showPendingBuff()
                    } else displayStateManager.resetBuffState()
                }
            }

            override fun onTick(millisUntilFinished: Long) = Unit
        }.start()
    }

    override fun setQrData(bitmap: Bitmap, taglines: List<String>) {
        this.qrBitmap = bitmap
        this.taglines = taglines
        startQrDisplayTimer()
    }

    override fun startQrDisplayTimer(time: Int) {
        cancelQrTimers()
        showQr(true)
        qrDisplayTimer = object : CountDownTimer(
            TimeUnit.SECONDS.toMillis(time.toLong()),
            ONE_SECOND
        ) {
            override fun onTick(millisUntilFinished: Long) = Unit

            override fun onFinish() {
                if (BuffSdk.qrCodeFrequency > 0) {
                    startQrIdleTimer()
                } else {
                    showQr(false)
                }
            }
        }.start()
    }

    override fun startLiveStatsTimer() {
        if (liveStatsTimerIsRunning) {
            return
        }
        liveStatsTimerIsRunning = true
        liveStatsTimer = object : CountDownTimer(
            TimeUnit.SECONDS.toMillis(Long.MAX_VALUE),
            TWO_SECONDS
        ) {
            override fun onTick(millisUntilFinished: Long) {
                buffsStateResolver?.displayLiveStats()
            }

            override fun onFinish() {
                liveStatsTimerIsRunning = false
            }
        }.start()
        buffsStateResolver?.displayLiveStats()
    }

    private fun startQrIdleTimer() {
        showQr(false)
        qrIdleTimer = object : CountDownTimer(
            TimeUnit.SECONDS.toMillis(BuffSdk.qrCodeFrequency.toLong()),
            ONE_SECOND
        ) {
            override fun onTick(millisUntilFinished: Long) = Unit

            override fun onFinish() {
                startQrDisplayTimer()
            }
        }.start()
    }

    private fun showQr(show: Boolean) {
        qrBitmap?.let {
            _showQrState.postValue(QrUiData(show, it, taglines))
        }
    }

    override fun onAnswerSelected(isLive: Boolean) {
        answerSelected = true
        timerValueWhenUserSelectedAnswer = _timerValue.value?.first?.let {
            timerInitialValue / 1000 - it
        } ?: -1L
        if (!isLive) {
            cancelBuffTimer()
        }
    }

    override fun onSliderAnswerSelected(answerId: String) {
        _sliderTimer.value = answerId
    }

    private fun getBuffVisibilityTime(buffCompiled: AnyBuffCompiled) =
        TimeUnit.SECONDS.toMillis(buffCompiled.timeToDisplay().toLong())

    private fun cancelBuffTimer() {
        val timer = buffCountDownTimer ?: return
        buffCountDownTimer = null
        timer.cancel()
        answerSelected = false
        timerInitialValue = -1
        timerValueWhenUserSelectedAnswer = -1
    }

    private fun cancelAnswerTimer() {
        val timer = answerCountDownTimer ?: return
        answerCountDownTimer = null
        timer.cancel()
    }

    private fun cancelCloseTimer() {
        val timer = closeBuffTimer ?: return
        closeBuffTimer = null
        timer.cancel()
    }

    private fun cancelIdleTimer() {
        val timer = idleCountDownTimer ?: return
        idleCountDownTimer = null
        timer.cancel()
    }

    private fun cancelQrTimers() {
        qrDisplayTimer?.cancel()
        qrIdleTimer?.cancel()
    }

    private fun cancelLiveStatsTimer() {
        liveStatsTimer?.cancel()
        liveStatsTimerIsRunning = false
    }

    companion object {
        private val ONE_SECOND = TimeUnit.SECONDS.toMillis(1)
        val TWO_SECONDS = TimeUnit.SECONDS.toMillis(2)
        private val THREE_SECONDS = TimeUnit.SECONDS.toMillis(3)
        const val SLIDER_INITIAL_STATE = ""
    }
}
