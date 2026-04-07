package com.buffup.sdk.common.stream

import androidx.core.net.toUri
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.QrUtils
import com.buffup.sdk.common.QrUtils.getQueryParameterIgnoreCase

internal interface StreamQrParser {

    sealed class QrData {
        data class ScreenData(val screenId: String) : QrData()
        data class StreamData(val streamId: String?, val providerId: String?) : QrData()
    }

    fun parseQrContent(qrContent: String): QrData?
}

internal class StreamQrParserImpl : StreamQrParser {

    override fun parseQrContent(qrContent: String): StreamQrParser.QrData? {
        val uri = qrContent.toUri()
        val clientName = uri.getQueryParameterIgnoreCase(QrUtils.CLIENT_NAME)
        if (!BuffSdk.isSDKInitialized || clientName != BuffSdk.getClientScope().account)
            return null
        val screenId = uri.getQueryParameterIgnoreCase(QrUtils.SCREEN_ID)
        return if (screenId != null) {
            StreamQrParser.QrData.ScreenData(screenId)
        } else {
            val streamId = uri.getQueryParameterIgnoreCase(QrUtils.STREAM_ID)
            val providerId = uri.getQueryParameterIgnoreCase(QrUtils.PROVIDER_ID)
            if (streamId != null || providerId != null) {
                StreamQrParser.QrData.StreamData(streamId, providerId)
            } else {
                null
            }
        }
    }
}