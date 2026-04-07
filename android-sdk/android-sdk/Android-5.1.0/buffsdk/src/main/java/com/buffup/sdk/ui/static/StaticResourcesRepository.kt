package com.buffup.sdk.ui.static

import timber.log.Timber
import java.io.BufferedInputStream
import java.net.HttpURLConnection
import java.net.URL

internal interface StaticResourcesRepository {
    suspend fun getHTML(sourceURL: String): String?
}

internal class StaticResourcesRepositoryImpl : StaticResourcesRepository {
    override suspend fun getHTML(sourceURL: String): String? {
        var content: String? = null
        var urlConnection: HttpURLConnection? = null
        try {
            val url = URL(sourceURL)
            urlConnection = url.openConnection() as HttpURLConnection
            val stream = BufferedInputStream(urlConnection.inputStream)
            content = stream.bufferedReader().use { it.readText() }
        } catch (ex: Exception) {
            Timber.e(ex)
        } finally {
            urlConnection?.disconnect()
        }
        return content
    }
}
