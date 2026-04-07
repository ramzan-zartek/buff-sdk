package com.buffup.sdk.data.repositories.screen

import com.buffup.sdk.data.api.models.screen.CreateScreenRequest
import com.buffup.sdk.data.api.models.screen.toDomainModel
import com.buffup.sdk.data.api.services.ScreenService
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.screen.ScreenData
import com.buffup.sdk.ui.config.deviceconfig.DeviceConfigProvider

internal interface ScreenRepository {

    suspend fun createScreen(streamId: String): DataResult<ScreenData>

    suspend fun getScreenData(streamId: String): DataResult<ScreenData>

    suspend fun getScreenDataByScreenId(screenId: String): DataResult<ScreenData>
}

internal class ScreenRepositoryImpl(
    private val deviceConfigProvider: DeviceConfigProvider,
    private val screenService: ScreenService
) : ScreenRepository {

    var screenData: ScreenData? = null

    override suspend fun createScreen(streamId: String): DataResult<ScreenData> {
        return try {
            val deviceId = deviceConfigProvider.getDeviceId()
            val result = screenService.registerScreen(CreateScreenRequest(streamId, deviceId))
            DataResult.Success(result.toDomainModel())
        } catch (e: Exception) {
            DataResult.Failure(e)
        }
    }

    override suspend fun getScreenData(streamId: String): DataResult<ScreenData> {
        screenData?.let {
            return DataResult.Success(it)
        }
        return createScreen(streamId)
    }

    override suspend fun getScreenDataByScreenId(screenId: String): DataResult<ScreenData> {
        return try {
            val result = screenService.getScreenDataFromScreenId(screenId)
            DataResult.Success(result.toDomainModel())
        } catch (e: Exception) {
            DataResult.Failure(e)
        }
    }
}
