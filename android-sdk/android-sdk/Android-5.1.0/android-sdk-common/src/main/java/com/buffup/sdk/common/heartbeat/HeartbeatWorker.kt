package com.buffup.sdk.common.heartbeat

import android.os.Build
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.BuildConfig
import com.buffup.sdk.data.api.models.auth.isGuest
import com.buffup.sdk.data.api.models.heartbeat.DeviceDescriptorDto
import com.buffup.sdk.data.api.models.heartbeat.HeartbeatRequestDto
import com.buffup.sdk.data.api.models.heartbeat.OperationSystemDescriptorDto
import com.buffup.sdk.data.api.services.HeartbeatService
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.ui.config.deviceconfig.DeviceConfigProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.TimeZone

internal interface HeartbeatWorker {

    fun start(streamId: String)

    fun stop()
}

internal class HeartbeatWorkerImpl(
    private val heartbeatService: HeartbeatService,
    private val deviceConfigProvider: DeviceConfigProvider,
    private val userDataStore: UserDataStore
): HeartbeatWorker {

    private val timeZoneOffset: Int
    private var coroutineScope: CoroutineScope? = null

    init {
        val timeZone: TimeZone = TimeZone.getDefault()
        val offsetInMillis: Int = timeZone.rawOffset
        timeZoneOffset = offsetInMillis / (1000 * 60 * 60)
    }

    override fun start(streamId: String) {
        coroutineScope = CoroutineScope(Job() + Dispatchers.IO)
        coroutineScope?.launch {
            while(isActive) {
                val heartbeatRequestDto = HeartbeatRequestDto(
                    streamId = streamId,
                    device = DeviceDescriptorDto(
                        id = deviceConfigProvider.getDeviceId(),
                        name = Build.MODEL
                    ),
                    loggedIn = userDataStore.getUserData().isGuest().not(),
                    sdkVersion = BuildConfig.VERSION_NAME,
                    operationSystemDescriptorDto = OperationSystemDescriptorDto(
                        name = "Android",
                        version = Build.VERSION.RELEASE,
                        language = Locale.getDefault().displayLanguage,
                        locale = Locale.getDefault().language
                    ),
                    timezoneOffset = timeZoneOffset,
                    platform = if (BuffSdk.isTvMode) "androidTV" else "android"
                )
                try {
                    heartbeatService.heartbeat(heartbeatRequestDto)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(DELAY)
            }
        }
    }

    override fun stop() {
        coroutineScope?.cancel()
    }

    private companion object {
        private const val DELAY = 60_000L
    }
}