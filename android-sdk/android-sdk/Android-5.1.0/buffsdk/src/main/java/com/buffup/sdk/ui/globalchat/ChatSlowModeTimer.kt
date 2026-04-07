package com.buffup.sdk.ui.globalchat

import android.os.CountDownTimer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.TimeUnit

internal interface ChatSlowModeTimer {

    val timerValue: StateFlow<Int>

    fun init(slowModeValue: Int)

    fun startTimer()

    fun forceStartTimer(timerValue: Int)

    fun release()
}

internal class ChatSlowModeTimerImpl : ChatSlowModeTimer {

    private val _timerValue = MutableStateFlow(0)
    override val timerValue: StateFlow<Int> = _timerValue

    private var slowModeValue = 0

    private var countDownTimer: CountDownTimer? = null

    override fun init(slowModeValue: Int) {
        this.slowModeValue = slowModeValue
    }

    override fun startTimer() {
        countDownTimer?.cancel()
        startTimer(slowModeValue)
    }

    override fun forceStartTimer(timerValue: Int) {
        countDownTimer?.cancel()
        startTimer(timerValue)
    }

    private fun startTimer(timerValue: Int) {
        countDownTimer = object : CountDownTimer(TimeUnit.SECONDS.toMillis(timerValue.toLong()), ONE_SECOND) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished)
                _timerValue.value = seconds.toInt()
            }

            override fun onFinish() {
                _timerValue.value = 0
            }
        }.start()
    }

    override fun release() {
        countDownTimer?.cancel()
        slowModeValue = 0
        _timerValue.value = 0
    }

    private companion object {
        private val ONE_SECOND = TimeUnit.SECONDS.toMillis(1)
    }
}