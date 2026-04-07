package com.buffup.sdk.ui.buffs.managers

import com.buffup.sdk.data.api.models.voteable.VoteableEngagementResponse
import com.buffup.sdk.ui.buffs.data.*
import org.koin.core.component.KoinComponent

internal interface BuffsAnswerStateManager : BuffsStateManager {
    var selectedAnswer: BuffAnswerCompiled?
    var selectionCount: Int
    var liveModeEnabled: Boolean

    fun clearAnswerData()
    fun onBuffShow(state: AnyBuffCompiled)
    fun selectAnswer(answerId: String, startTimer: Boolean, isGridBuff: Boolean)
    fun showLiveAnswers(engagementResponse: VoteableEngagementResponse)

}

internal class BuffsAnswerStateManagerImpl(
    private val displayStateManager: BuffsDisplayStateManager,
    private val timerStateManager: BuffsTimerStateManager,
) : BuffsAnswerStateManager, KoinComponent {
    override var selectedAnswer: BuffAnswerCompiled? = null
    override var selectionCount: Int = 0
    override var liveModeEnabled: Boolean = false
    private var shouldShowLiveStats: Boolean = false

    private var buffCompiled: AnyBuffCompiled? = null
    private var answers: List<BuffAnswerCompiled>? = null

    override fun onBuffClosed(byUser: Boolean) {}

    override fun clearAnswerData() {
        selectedAnswer = null
        selectionCount = 0
        answers = null
        buffCompiled = null
    }

    override fun onBuffShow(state: AnyBuffCompiled) {
        buffCompiled = state
        shouldShowLiveStats = liveModeEnabled && state.shouldShowLiveStats()
    }

    override fun selectAnswer(answerId: String, startTimer: Boolean, isGridBuff: Boolean) {
        if (selectedAnswer?.content?.answerId == answerId) {
            return
        }
        val cachedAnswers = answers ?: buffCompiled?.compiledOptions()
        answers = cachedAnswers?.map { buffAnswerState ->
            if (buffAnswerState.result is BuffAnswerResult.NotResolved) {
                when {
                    buffAnswerState.content.answerId == answerId -> {
                        onAnswerSelected(buffAnswerState, startTimer)
                        selectionCount++
                        buffAnswerState.recompile(
                            answerState = BuffAnswerNotResolvedState.SELECTED,
                            isLiveBuff = shouldShowLiveStats,
                            isGridBuff = isGridBuff
                        )
                    }
                    buffAnswerState.resultNotResolved?.answerState == BuffAnswerNotResolvedState.SELECTED ->
                        buffAnswerState.recompile(
                            answerState = BuffAnswerNotResolvedState.NOT_SELECTED,
                            isLiveBuff = shouldShowLiveStats,
                            isGridBuff = isGridBuff
                        )
                    else -> buffAnswerState.recompile(
                        shouldAnimate = false,
                        isLiveBuff = shouldShowLiveStats
                    )
                }
            } else buffAnswerState
        }
        displayStateManager.updateAnswers(answers)
    }

    override fun showLiveAnswers(engagementResponse: VoteableEngagementResponse) {
        val cachedAnswers = answers ?: buffCompiled?.compiledOptions()
        answers = cachedAnswers?.map { buffAnswerState ->
            buffAnswerState.recompile(engagementResponse)
        }
        displayStateManager.updateAnswers(answers)
    }

    private fun onAnswerSelected(answer: BuffAnswerCompiled, startTimer: Boolean) {
        val initialSelectedAnswer = selectedAnswer
        selectedAnswer = answer
        if (initialSelectedAnswer == null) {
            timerStateManager.onAnswerSelected(shouldShowLiveStats)
            displayStateManager.onAnswerSelected(shouldShowLiveStats)
            timerStateManager.startAnswerTimer(if (startTimer) ANSWER_TIMER_SECONDS else 0L)
        }
    }

    companion object {

        private const val ANSWER_TIMER_SECONDS = 2L
    }
}
