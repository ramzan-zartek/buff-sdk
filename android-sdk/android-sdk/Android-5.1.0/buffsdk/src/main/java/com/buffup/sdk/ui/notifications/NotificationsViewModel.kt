package com.buffup.sdk.ui.notifications

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.data.api.models.config.UserSettings
import com.buffup.sdk.data.repositories.buffs.BuffsRepository
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

internal class NotificationsViewModel(
    private val settingsDataStore: SettingsDataStore,
    buffsRepository: BuffsRepository,
    workDispatcher: CoroutineDispatcher,
    private val analytics: Analytics,
) : BaseViewModel() {
    private val _notificationsState = MutableLiveData<NotificationUiState>()
    val notificationsState: LiveData<NotificationUiState> = _notificationsState

    private val userSettings = MutableLiveData<UserSettings>()

    init {
        viewModelScope.launch(workDispatcher) {
            settingsDataStore.loadUserSettings().catch { ex ->
                Timber.e(ex)
            }.collect { userSettings ->
                this@NotificationsViewModel.userSettings.postValue(userSettings)
                val state =
                    if (userSettings?.isSnoozed == true) NotificationsState.SNOOZE
                    else NotificationsState.NORMAL
                _notificationsState.postValue(NotificationUiState(state, userSettings?.isUIHidden == false))
            }
        }

        buffsRepository.setMissedBuffsListener { onMissedBuff() }
    }

    private fun onMissedBuff() {
        val value = _notificationsState.value?.copy(
            notificationsState = NotificationsState.PLAY_BUFF
        ) ?: NotificationUiState(NotificationsState.PLAY_BUFF, true)
        _notificationsState.postValue(value)
    }

    fun resumeBuffs() {
        viewModelScope.launch {
            userSettings.value?.copy(
                isSnoozed = false,
            )?.apply {
                settingsDataStore.saveUserSettings(settings = this)
            }
        }
    }

    data class NotificationUiState(
        val notificationsState: NotificationsState,
        val showUI: Boolean
    )
}
