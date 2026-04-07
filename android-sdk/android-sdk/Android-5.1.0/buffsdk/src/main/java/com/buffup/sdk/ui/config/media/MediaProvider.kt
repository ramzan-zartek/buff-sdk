package com.buffup.sdk.ui.config.media

import com.buffup.sdk.data.api.models.config.Sound
import com.buffup.sdk.data.api.models.util.resolveSound
import com.buffup.sdk.data.repositories.config.ConfigDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal interface MediaProvider {
    suspend fun getMediaConfig(): Flow<Sound?>
}

internal class MediaProviderImp(
    private val configDataStore: ConfigDataStore
) : MediaProvider {

    override suspend fun getMediaConfig(): Flow<Sound?> {
        return configDataStore.loadStreamConfig().map { it?.config?.resolveSound() }
    }
}
