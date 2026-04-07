package com.buffup.sdk.ui.buffs.managers

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.common.LiveEvent
import com.buffup.sdk.models.buffs.BuffDisplayState
import com.buffup.sdk.models.buffs.DisplayState
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import org.koin.core.component.KoinComponent

internal interface BuffsDisplayStateManager : BuffsStateManager {
    val buffDisplayState: LiveData<BuffDisplayState>
    val displayState: LiveEvent<DisplayState>

    fun resetBuffState()
    fun onBuffCreate()
    fun onBuffEnqueue()
    fun onBuffShow(state: AnyBuffCompiled)
    fun updateAnswers(answers: List<BuffAnswerCompiled>?)
    fun onAnswerSelected(isLive: Boolean)
    fun onBonusPointsReceived(bonusPoints: Int?)
}

internal class BuffsDisplayStateManagerImpl : BuffsDisplayStateManager, KoinComponent {
    private val _buffDisplayState = MutableLiveData<BuffDisplayState>()
    private val _displayState = LiveEvent<DisplayState>()

    override val buffDisplayState: LiveData<BuffDisplayState> = _buffDisplayState
    override val displayState: LiveEvent<DisplayState> = _displayState

    override fun onBuffClosed(byUser: Boolean) {
        _displayState.value =
            _displayState.value?.copy(buffCompiled = null, bonusPoints = null, editable = true)
    }

    override fun resetBuffState() {
        _buffDisplayState.value = BuffDisplayState.READY
    }

    override fun onBuffCreate() {
        _buffDisplayState.value = BuffDisplayState.DISPLAYING
    }

    override fun onBuffEnqueue() {
        _buffDisplayState.value = BuffDisplayState.DISPLAYING_WITH_QUEUE
    }

    override fun onBuffShow(state: AnyBuffCompiled) {
        _displayState.value = DisplayState(
            buffCompiled = state,
            displayTimer = state.attributes.showTimer && state.timeToDisplay() != 0,
        )
    }

    override fun updateAnswers(answers: List<BuffAnswerCompiled>?) {
        _displayState.value = _displayState.value?.copy(updatedAnswers = answers)
    }

    override fun onAnswerSelected(isLive: Boolean) {
        _displayState.value = _displayState.value?.copy(
            displayTimer = true
        )
    }

    override fun onBonusPointsReceived(bonusPoints: Int?) {
        _displayState.value = _displayState.value?.copy(
            bonusPoints = bonusPoints,
            editable = false
        )
    }
}
