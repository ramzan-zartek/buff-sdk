package com.buffup.sdk.data.api.interceptors

import android.os.Build
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.BuildConfig
import com.buffup.sdk.common.Constants.Network.ANDROID
import com.buffup.sdk.common.Constants.Network.APPLICATION_JSON
import com.buffup.sdk.common.Constants.Network.HEADER_APP_VERSION
import com.buffup.sdk.common.Constants.Network.HEADER_BROADCASTER_ID
import com.buffup.sdk.common.Constants.Network.HEADER_CONTENT_TYPE
import com.buffup.sdk.common.Constants.Network.HEADER_DEVICE_ID
import com.buffup.sdk.common.Constants.Network.HEADER_DEVICE_MODEL
import com.buffup.sdk.common.Constants.Network.HEADER_DEVICE_OS_VERSION
import com.buffup.sdk.common.Constants.Network.HEADER_DEVICE_PLATFORM
import com.buffup.sdk.common.Constants.Network.HEADER_TIMEZONE
import com.buffup.sdk.di.BuffKoinComponent
import okhttp3.Interceptor
import okhttp3.Response
import java.util.*

internal class HeadersInterceptor : Interceptor, BuffKoinComponent {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder().apply {
            addHeader(HEADER_CONTENT_TYPE, APPLICATION_JSON)
            addHeader(HEADER_APP_VERSION, BuildConfig.VERSION_NAME)
            addHeader(HEADER_DEVICE_MODEL, "${Build.MANUFACTURER} ${Build.MODEL}")
            addHeader(HEADER_DEVICE_OS_VERSION, Build.VERSION.RELEASE)
            addHeader(HEADER_DEVICE_PLATFORM, ANDROID)
            addHeader(HEADER_DEVICE_ID, Build.ID)
            addHeader(HEADER_TIMEZONE, Calendar.getInstance().timeZone.id)
            addHeader(HEADER_BROADCASTER_ID, BuffSdk.getClientScope().account)
        }
        return chain.proceed(builder.build())
    }
}
