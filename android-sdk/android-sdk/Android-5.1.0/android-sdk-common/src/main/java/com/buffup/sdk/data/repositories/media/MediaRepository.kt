package com.buffup.sdk.data.repositories.media

import androidx.annotation.RawRes
import com.buffup.sdk.data.api.models.config.Sound
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.ui.config.media.MediaProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import timber.log.Timber

internal interface MediaRepository {
    fun play()
    fun play(path: String?)
    fun play(@RawRes rawResId: Int)
    fun stop()
    fun isPlaying(): Boolean
    fun release()
    fun setVolume(volume: Float)
    fun canChangeSoundSettings(): Boolean
    suspend fun observeUserSettings()
    suspend fun observeMediaConfig()
}

internal class MediaRepositoryImpl(
    private val mediaManager: MediaManager,
    private val mediaDataStore: MediaDataStore,
    private val settingsDataStore: SettingsDataStore,
    private val mediaProvider: MediaProvider,
) : MediaRepository {

    private var muted = false
    private val soundConfig: MutableStateFlow<Sound?> = MutableStateFlow(null)

    override suspend fun observeUserSettings() {
        settingsDataStore.loadUserSettings().catch { ex ->
            Timber.e(ex)
        }.collect { userSettings ->
            muted = userSettings?.isMuted == true
        }
    }

    override suspend fun observeMediaConfig() {
        mediaProvider.getMediaConfig().catch { ex ->
            Timber.e(ex)
        }.collect {
            soundConfig.value = it
        }
    }

    override fun play() {
        if (!isMuted()) {
            play(mediaDataStore.getMedia())
        }
    }

    override fun play(path: String?) {
        path?.let { mediaManager.playSound(it) }
    }

    override fun play(@RawRes rawResId: Int) {
        if (!isMuted()) {
            mediaManager.playSound(rawResId)
        }
    }

    private fun isMuted(): Boolean {
        return (soundConfig.value?.playSoundOnBuff == false || muted)
    }

    override fun stop() {
        mediaManager.stop()
    }

    override fun isPlaying(): Boolean {
        return mediaManager.isPlaying()
    }

    override fun release() {
        mediaManager.release()
    }

    override fun canChangeSoundSettings(): Boolean {
        return soundConfig.value?.playSoundOnBuff == true
    }

    override fun setVolume(volume: Float) {
        mediaManager.volume = volume
    }
}
