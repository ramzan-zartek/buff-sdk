package com.buffup.app.model

import android.content.SharedPreferences
import com.buffup.app.BuildConfig
import com.buffup.app.data.SettingsRestService

interface SettingsRepository {

    fun getClientAccount(): String

    fun setClientAccount(name: String)

    fun getVideoUrl(): String

    fun setVideoUrl(url: String)

    suspend fun getVideList(): List<VideoContent>

    suspend fun getClientList(): List<String>
}

class SettingsRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
    private val settingsRestService: SettingsRestService
) : SettingsRepository {

    override fun getClientAccount(): String {
        return when (BuildConfig.FLAVOR) {
            FLAVOR_DEV ->  ACCOUNT_SPORTBUFF //ACCOUNT_DEVELOP
            FLAVOR_STAGING -> ACCOUNT_QA
            else -> {
                getStoredClientAccount() ?: ACCOUNT_SPORTBUFF
            }
        }
    }

    private fun getStoredClientAccount(): String? {
        return sharedPreferences.getString(KEY_CLIENT_ACCOUNT, null)
    }

    override fun setClientAccount(name: String) {
        sharedPreferences.edit().putString(KEY_CLIENT_ACCOUNT, name).apply()
    }

    override fun getVideoUrl(): String {
        return sharedPreferences.getString(KEY_VIDEO_URL, null) ?: DEFAULT_VIDEO_URL
    }

    override fun setVideoUrl(url: String) {
        sharedPreferences.edit().putString(KEY_VIDEO_URL, url).apply()
    }

    override suspend fun getVideList(): List<VideoContent> {
        return try {
            val result = settingsRestService.getVideList()
            result.files.map { VideoContent(it.title, it.url) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getClientList(): List<String> {
        return try {
            val result = settingsRestService.getClientList()
            result.accounts
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val KEY_CLIENT_ACCOUNT = "clientAccount"
        private const val KEY_VIDEO_URL = "videoUrl"

        private const val FLAVOR_DEV = "dev"
        private const val FLAVOR_STAGING = "staging"

        private const val ACCOUNT_DEVELOP = "develop"
        private const val ACCOUNT_QA = "qa"
        private const val ACCOUNT_SPORTBUFF = "sandbox"

        private const val DEFAULT_VIDEO_URL = "https://buffup-public.s3.eu-west-2.amazonaws.com/video/fwc18_final_footage.mp4"
    }
}