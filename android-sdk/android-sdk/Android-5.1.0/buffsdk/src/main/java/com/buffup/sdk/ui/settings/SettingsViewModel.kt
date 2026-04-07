package com.buffup.sdk.ui.settings

import androidx.annotation.MainThread
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.Analytics.Companion.REACTIONS_SNOOZED
import com.buffup.sdk.common.analytics.Analytics.Companion.REACTION_SNOOZE_DISABLED
import com.buffup.sdk.common.analytics.EventParam
import com.buffup.sdk.data.api.models.config.UserSettings
import com.buffup.sdk.data.api.models.stream.StreamResult
import com.buffup.sdk.data.repositories.media.MediaRepository
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.data.repositories.stream.StreamRepository
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.stream.Stream
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class SettingsViewModel(
    private val streamId: String,
    private val settingsDataStore: SettingsDataStore,
    private val streamRepository: StreamRepository,
    private val mediaRepository: MediaRepository,
    private val workDispatcher: CoroutineDispatcher,
    private val analytics: Analytics,
) : BaseViewModel() {

    private val _stream = MutableLiveData<Stream>()
    val stream: LiveData<Stream> = _stream

    private val _languages = MutableLiveData<List<Language>>()
    val languages: LiveData<List<Language>> = _languages

    private val _settingsConfig = MutableLiveData<SettingsConfig>()
    val settingsConfig: LiveData<SettingsConfig> = _settingsConfig
    val languagePreference: LiveData<Language> = _settingsConfig.map { settings ->
        return@map _languages.value?.find {
            it == settings.userSettings.language
        } ?: Constants.Language.Fallback
    }

    init {
        viewModelScope.launch(workDispatcher) {
            loadStreamData()
        }
    }

    @MainThread
    fun snoozeBuffs(snooze: Boolean = true, hideUI: Boolean = false) {
        viewModelScope.launch(workDispatcher) {
            _settingsConfig.value?.let { settingsConfig ->
                settingsConfig.copy(
                    userSettings = settingsConfig.userSettings.copy(
                        isSnoozed = snooze,
                        isUIHidden = hideUI
                    )
                ).apply {
                    settingsDataStore.saveUserSettings(settings = this.userSettings)
                }
            }
        }
    }

    @MainThread
    fun setReactionsEnabled(enabled: Boolean) {
        analytics.track(REACTIONS_SNOOZED, EventParam(REACTION_SNOOZE_DISABLED, !enabled))
        updateSettings(isReactionsEnabled = enabled)
    }

    @MainThread
    fun updateSettings(
        isMuted: Boolean? = null,
        language: Language? = null,
        isReactionsEnabled: Boolean? = null
    ) {
        viewModelScope.launch(workDispatcher) {
            language?.let {
                analytics.track(
                    Analytics.LANGUAGE_CHANGED, EventParam(
                        Analytics.LANGUAGE, language
                    )
                )
            }
            _settingsConfig.value?.let { settingsConfig ->
                settingsConfig.copy(
                    userSettings = settingsConfig.userSettings.copy(
                        isMuted = isMuted ?: settingsConfig.userSettings.isMuted,
                        languageCode = language
                            ?: settingsConfig.userSettings.languageCode,
                        isReactionsEnabled = isReactionsEnabled ?: settingsConfig.userSettings.isReactionsEnabled
                    )
                ).apply {
                    if (this.userSettings.isMuted) {
                        analytics.add(Analytics.MUTE_ACTIVATED)
                    } else {
                        analytics.add(Analytics.MUTE_DEACTIVATED)
                    }
                    settingsDataStore.saveUserSettings(settings = this.userSettings)
                }
            }
        }
    }

    private suspend fun loadStreamData() {
        val result = withContext(workDispatcher) { streamRepository.getStream(streamId) }
        if (result is StreamResult.Success) {
            val data = result.data
            val canChangeSoundSettings = mediaRepository.canChangeSoundSettings()
            _stream.postValue(data)
            _languages.postValue(data.languages)
            getSettings(data.languages).collect {
                it?.let { userSettings ->
                    _settingsConfig.postValue(SettingsConfig(userSettings, canChangeSoundSettings))
                }
            }
        }
    }

    private suspend fun getSettings(languages: List<Language>): Flow<UserSettings?> {
        return settingsDataStore.loadUserSettings().map { settings ->
            val defaultLanguage by lazy {
                languages.firstOrNull() ?: Constants.Language.Fallback
            }
            if (settings == null || languages.none { language -> language == settings.language }) {
                return@map (settings ?: UserSettings()).copy(
                    languageCode = defaultLanguage,
                ).apply { settingsDataStore.saveUserSettings(settings = this) }
            }
            return@map settings
        }
    }

    fun setBuffSoundVolume(volume: Int) {
        val volumePercentage = (volume.toFloat() / MAX_VOLUME.toFloat())
        mediaRepository.setVolume(volumePercentage)
    }

    companion object {
        const val MAX_VOLUME = 5
    }
}
