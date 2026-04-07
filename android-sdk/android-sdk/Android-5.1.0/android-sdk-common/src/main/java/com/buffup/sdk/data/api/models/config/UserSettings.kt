package com.buffup.sdk.data.api.models.config

import com.buffup.sdk.common.Constants
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName

internal data class UserSettings(
    @SerializedName("is_muted")
    val isMuted: Boolean = false,
    @SerializedName("language_code")
    val languageCode: String = Constants.Language.Fallback,
    @SerializedName("is_snoozed")
    val isSnoozed: Boolean = false,
    @SerializedName("is_ui_hidden")
    val isUIHidden: Boolean = false,
    @SerializedName("isReactionsEnabled")
    val isReactionsEnabled: Boolean = true
) {
    val language: Language
        get() = languageCode
}
