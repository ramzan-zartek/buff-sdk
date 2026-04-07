package com.buffup.sdk.ui.buffs

import android.graphics.Bitmap

data class QrUiData(
    val show: Boolean,
    val qrData: Bitmap,
    val taglines: List<String>
)
