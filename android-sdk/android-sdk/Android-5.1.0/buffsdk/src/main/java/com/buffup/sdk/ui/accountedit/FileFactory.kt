package com.buffup.sdk.ui.accountedit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

internal class FileFactory {

    @Suppress("DEPRECATION")
    fun createFile(context: Context, uri: Uri): File {
        val bitmap = getBitmap(context, uri)
        return createFile(bitmap, FILE_NAME, context)
    }

    fun createFile(context: Context, @DrawableRes drawableRes: Int): File {
        val bitmap = getBitmap(context, drawableRes)
        return createFile(bitmap, FILE_NAME, context)
    }

    private fun getBitmap(context: Context, uri: Uri): Bitmap =
        if (Build.VERSION.SDK_INT >= 29) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }

    private fun getBitmap(context: Context, @DrawableRes drawableRes: Int): Bitmap {
        val drawable = ContextCompat.getDrawable(context, drawableRes)!!
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun createFile(bitmap: Bitmap, fileName: String, context: Context): File {
        val file = File(context.cacheDir, fileName)
        val outputStream = ByteArrayOutputStream()
        val resizedBitmap = resizeBitmap(bitmap)
        resizedBitmap.compress(Bitmap.CompressFormat.PNG, IMAGE_COMPRESS_QUALITY, outputStream)

        val bitmapData = outputStream.toByteArray()
        var fileOutputStream: FileOutputStream
        kotlin.runCatching {
            fileOutputStream = FileOutputStream(file)
            fileOutputStream.write(bitmapData)
            fileOutputStream.flush()
            fileOutputStream.close()
        }.onFailure {
            Timber.i("Error while creating file $it")
        }
        return file
    }

    private fun resizeBitmap(bitmap: Bitmap): Bitmap {
        val outputHeight = IMAGE_MAX_HEIGHT_PX
        if (bitmap.height == 0) return bitmap

        val outputWidth = IMAGE_MAX_HEIGHT_PX * bitmap.width / bitmap.height
        return Bitmap.createScaledBitmap(bitmap, outputWidth, outputHeight, true)
    }

    companion object {
        const val IMAGE_MAX_HEIGHT_PX = 270
        const val IMAGE_COMPRESS_QUALITY = 80
        const val FILE_NAME = "avatarImage.png"
    }
}
