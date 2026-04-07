package com.buffup.sdk.ui.config.deviceconfig

import android.content.Context
import android.provider.Settings

internal interface DeviceConfigProvider {

    fun getDeviceId(): String
}

class DeviceConfigProviderImpl(
    val context: Context
) : DeviceConfigProvider {

    override fun getDeviceId(): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
}
