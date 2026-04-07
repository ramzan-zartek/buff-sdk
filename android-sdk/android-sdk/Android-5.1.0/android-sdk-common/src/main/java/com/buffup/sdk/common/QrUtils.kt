package com.buffup.sdk.common

import android.graphics.Bitmap
import android.net.Uri
import net.glxn.qrgen.android.QRCode

object QrUtils {

    fun generateQrFromScreenId(baseUrl: String, screenId: String?, client: String): Bitmap {
        val qrCodeContent = "$baseUrl?$SCREEN_ID=$screenId&$CLIENT_NAME=$client"
        return generateQr(qrCodeContent)
    }

    fun generateQr(url: String): Bitmap {
        return QRCode.from(url).withSize(1000, 1000).bitmap()
    }

    fun Uri.getQueryParameterIgnoreCase(key: String): String? {
        val keys = this.queryParameterNames
        val matchingKey = keys.firstOrNull { it.equals(key, ignoreCase = true) }
        return matchingKey?.let {
            this.getQueryParameter(it)
        }
    }

    const val SCREEN_ID = "screenID"
    const val CLIENT_NAME = "clientName"
    const val STREAM_ID = "streamID"
    const val PROVIDER_ID = "providerID"
}
