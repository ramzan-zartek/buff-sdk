package com.buffup.sdk.data.api.models.clientconfig

import com.google.gson.annotations.SerializedName

internal data class SdkConfigDto(
    @SerializedName("externalLinks")
    val externalLinks: Boolean,
    @SerializedName("features")
    val features: FeaturesConfigDto
)

internal data class FeaturesConfigDto(
    @SerializedName("leaderboard")
    val leaderboardNavigationTabConfig: NavigationTabConfigDto?,
    @SerializedName("profile")
    val profileNavigationTabConfig: NavigationTabConfigDto?,
    @SerializedName("friends")
    val friendsNavigationTabConfig: NavigationTabConfigDto?,
    @SerializedName("chat")
    val chatNavigationTabConfig: NavigationTabConfigDto?
)

internal data class NavigationTabConfigDto(
    @SerializedName("enabled")
    val enabled: Boolean
)