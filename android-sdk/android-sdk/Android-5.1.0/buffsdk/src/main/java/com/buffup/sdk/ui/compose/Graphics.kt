package com.buffup.sdk.ui.compose

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

fun maskDestinationIn(
    source: Drawable,
    destination: Drawable,
    width: Int,
    height: Int = width,
): ImageBitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    canvas.drawBitmap(destination.toBitmap(width, height), 0F, 0F, paint)
    val mode: PorterDuff.Mode = PorterDuff.Mode.DST_IN
    paint.xfermode = PorterDuffXfermode(mode)
    canvas.drawBitmap(source.toBitmap(width, height), 0F, 0F, paint)
    return bitmap.asImageBitmap()
}
