package com.buffup.sdk.data.repositories.config

import com.buffup.sdk.data.api.models.config.*
import com.buffup.sdk.data.api.services.ConfigService
import com.buffup.sdk.models.DataResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import timber.log.Timber

internal interface ConfigRepository {
    suspend fun getStreamConfig(): DataResult<StreamConfig>

    suspend fun getCachedStreamConfig(): StreamConfig?
    suspend fun fetchPositionConfig()
    fun getStore(): ConfigDataStore
    suspend fun getPositionConfigFlow(): Flow<PositionConfig?>
    suspend fun saveComponentPositionConfigForLandscape(componentPositionConfig: ComponentPositionConfig)
    suspend fun saveComponentPositionConfigForPortrait(componentPositionConfig: ComponentPositionConfig)
}

internal class ConfigRepositoryImpl(
    private val configService: ConfigService,
    private val configDataStore: ConfigDataStore,
    private val userConfigDataStore: UserConfigDataStore,
    private val streamId: String,
) : ConfigRepository {

    override suspend fun getStreamConfig(): DataResult<StreamConfig> {
        var data: StreamConfig? = null
        var error: Throwable? = null
        try {
            data = configService.getStreamConfig(streamId = streamId)
        } catch (ex: Throwable) {
            error = ex
            Timber.e(ex)
        }
        val streamConfig = configDataStore.saveStreamConfig(data)
        return if (streamConfig != null) DataResult.Success(streamConfig)
        else DataResult.Failure(error ?: Exception("Unable to load StreamConfig"))
    }

    override suspend fun getCachedStreamConfig(): StreamConfig? {
        return configDataStore.getStreamConfig()
    }

    override suspend fun fetchPositionConfig() {
        var data: StreamConfig? = null
        try {
            data = configService.getStreamConfig(streamId = streamId)
        } catch (ex: Throwable) {
            Timber.e(ex)
        }
        configDataStore.saveStreamConfig(data)
    }

    override fun getStore(): ConfigDataStore = configDataStore

    override suspend fun getPositionConfigFlow(): Flow<PositionConfig?> {
        return configDataStore.loadStreamConfig()
            .combine(userConfigDataStore.loadUserPositionConfig()) { streamConfig, userConfig ->
                streamConfig?.positionConfig?.merge(userConfig)
            }
    }

    override suspend fun saveComponentPositionConfigForLandscape(componentPositionConfig: ComponentPositionConfig) {
        userConfigDataStore.saveComponentPositionConfigForLandscape(componentPositionConfig)
    }

    override suspend fun saveComponentPositionConfigForPortrait(componentPositionConfig: ComponentPositionConfig) {
        userConfigDataStore.saveComponentPositionConfigForPortrait(componentPositionConfig)
    }

    private fun PositionConfig.merge(
        orientationComponentPositionConfig: OrientationComponentPositionConfig?
    ): PositionConfig {
        val landscapeConfig = orientationComponentPositionConfig?.landscape
        val portraitConfig = orientationComponentPositionConfig?.portrait
        val landscapeConfigToCopy = if (this.isLeaderboardDraggable && landscapeConfig != null) {
            landscapeConfig
        } else {
            this.landscapePositionConfigData?.leaderboardPositionConfig
        }
        val portraitConfigToCopy = if (this.isLeaderboardDraggable && portraitConfig != null) {
            portraitConfig
        } else {
            this.portraitPositionConfigData?.leaderboardPositionConfig
        }
        return this.copy(
            landscapePositionConfigData = this.landscapePositionConfigData?.copy(
                leaderboardPositionConfig = landscapeConfigToCopy!!
            ),
            portraitPositionConfigData = this.portraitPositionConfigData?.copy(
                leaderboardPositionConfig = portraitConfigToCopy!!
            ),
        )
    }
}
