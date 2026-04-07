package com.buffup.sdk.data.repositories.reactions

import com.buffup.sdk.domain.model.DirectionConfig
import com.buffup.sdk.domain.model.ReactionsConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal interface ReactionsDataStore {

    fun getReactions(): Flow<ReactionsConfig>

    fun storeReactions(reactionsConfig: ReactionsConfig)
}

internal class ReactionsDataStoreImpl : ReactionsDataStore {

    private val reactionsFlow = MutableStateFlow(ReactionsConfig(false, DirectionConfig.HORIZONTAL, emptyList()))

    override fun getReactions(): Flow<ReactionsConfig> = reactionsFlow

    override fun storeReactions(reactionsConfig: ReactionsConfig) {
        reactionsFlow.update { reactionsConfig }
    }
}