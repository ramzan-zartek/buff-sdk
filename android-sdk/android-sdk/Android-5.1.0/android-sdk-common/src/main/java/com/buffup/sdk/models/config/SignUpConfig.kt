package com.buffup.sdk.models.config

import com.buffup.sdk.common.Constants
import java.util.*

internal data class SignUpConfig(
    val termsOfServiceUrl: String?,
    val privacyPolicyUrl: String?,
    val signUpMessages: SignUpMessages
)

internal data class SignUpMessagesConfig(
    val leaderboardBanner: String? = null,
    val settingsTab: String? = null,
    val profileTab: String? = null,
    val friendsTab: String? = null,
    val buffInfoPill: String? = null,
    val reactionsTab: String? = null
)

internal class SignUpMessages : HashMap<String, SignUpMessagesConfig>() {

    fun get(): SignUpMessagesConfig? {
        return this[Locale.getDefault().language] ?: this[Constants.Language.Fallback]
    }
}