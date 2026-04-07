package com.buffup.sdk.data.repositories.media

import android.content.Context
import timber.log.Timber
import java.io.File
import java.net.URL

internal interface MediaDataStore {
    suspend fun saveMedia(url: String)
    fun getMedia(): String?
}

internal class MediaDataStoreImp(val context: Context) : MediaDataStore {

    companion object {
        private const val FILE_NAME = "media-sound.mp3"
    }

    override suspend fun saveMedia(url: String) {
        try {
            URL(url).openStream().use { input ->
                context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use { output ->
                    input.copyTo(output)
                }
            }
        } catch (ex: Exception) {
            Timber.e(ex)
        }
    }

    override fun getMedia(): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.absolutePath else null
        } catch (exception: Exception) {
            null
        }
    }
}
