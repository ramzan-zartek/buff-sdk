package com.buffup.sdk.ui.settings

import com.buffup.sdk.data.api.models.config.UserSettings

internal data class SettingsConfig(
    val userSettings: UserSettings,
    val showSoundToggle: Boolean = true
)
