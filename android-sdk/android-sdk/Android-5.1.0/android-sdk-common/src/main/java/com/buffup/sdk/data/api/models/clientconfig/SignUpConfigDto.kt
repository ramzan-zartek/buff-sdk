package com.buffup.sdk.data.api.models.clientconfig

import com.google.gson.annotations.SerializedName

internal data class SignUpConfigDto(
    @SerializedName("termsOfService")
    val termsOfService: String?,
    @SerializedName("privacyPolicy")
    val privacyPolicy: String?,
    @SerializedName("localisations")
    val signUpMessages: Map<String, SignUpMessagesConfigDto>
)

internal data class SignUpMessagesConfigDto(
    @SerializedName("leaderboardBanner")
    val leaderboardBanner: String? = null,
    @SerializedName("settingsTab")
    val settingsTab: String? = null,
    @SerializedName("profileTab")
    val profileTab: String? = null,
    @SerializedName("friendsTab")
    val friendsTab: String? = null,
    @SerializedName("buffInfoPill")
    val buffInfoPill: String? = null,
    @SerializedName("reactionsTab")
    val reactionsTab: String? = null
)