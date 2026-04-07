package com.buffup.sdk.data.repositories.score

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal interface ScoreRepository {
    fun getPoints(): StateFlow<Int>
    fun setPoints(rank: Int)
}

internal class ScoreRepositoryImpl : ScoreRepository {
    private val pointsFlow: MutableStateFlow<Int> = MutableStateFlow(0)

    override fun getPoints(): StateFlow<Int> = pointsFlow
    override fun setPoints(rank: Int) {
        pointsFlow.value = rank
    }
}
