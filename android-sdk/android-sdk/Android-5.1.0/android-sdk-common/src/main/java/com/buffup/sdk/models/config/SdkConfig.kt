package com.buffup.sdk.models.config

internal data class SdkConfig(
    val externalLinks: Boolean,
    val features: FeaturesConfig
)

internal data class FeaturesConfig(
    val leaderboardNavigationTabConfig: NavigationTabConfig,
    val profileNavigationTabConfig: NavigationTabConfig,
    val friendsNavigationTabConfig: NavigationTabConfig,
    val chatNavigationTabConfig: NavigationTabConfig
)

internal data class NavigationTabConfig(
    val enabled: Boolean
)

internal fun FeaturesConfig.isOnlySettings(): Boolean {
    return this.leaderboardNavigationTabConfig.enabled.not()
            && this.profileNavigationTabConfig.enabled.not()
            && this.friendsNavigationTabConfig.enabled.not()
}

