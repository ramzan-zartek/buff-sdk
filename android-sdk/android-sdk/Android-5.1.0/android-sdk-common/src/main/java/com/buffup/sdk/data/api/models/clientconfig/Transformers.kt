package com.buffup.sdk.data.api.models.clientconfig

import com.buffup.sdk.models.config.*


private const val LINE = "line%s"
private const val LANGUAGES = "languages"

internal fun ClientConfigDto.transform(): ClientConfig {
    return ClientConfig(
        tvConfig = this.tvConfig?.transform(),
        sdkConfig = this.sdkConfig?.transform(),
        signUpConfig = this.signUpConfig?.transform()
    )
}

internal fun TvConfigDto.transform(): TvConfig {
    val url = this.qrCode.url
    val languages = mutableListOf<String>()
    this.qrCode.text.get(LANGUAGES).asJsonArray.toList().apply {
        for (element in this) {
            languages.add(element.asString)
        }
    }
    val taglines = hashMapOf<String, List<String>>()
    languages.forEach {
        val jsonObjet = this.qrCode.text.get(it).asJsonObject
        val list = mutableListOf<String>()
        for (i in 1..3) {
            jsonObjet.get(LINE.format(i))?.asString?.let { line ->
                if (line.isNotEmpty()) {
                    list.add(line)
                }
            }
        }
        taglines[it] = list
    }
    return TvConfig(url, languages, taglines)
}

internal fun SdkConfigDto.transform(): SdkConfig {
    return SdkConfig(
        this.externalLinks,
        this.features.transform()
    )
}

internal fun FeaturesConfigDto.transform(): FeaturesConfig {
    return FeaturesConfig(
        leaderboardNavigationTabConfig = this.leaderboardNavigationTabConfig.transform(),
        profileNavigationTabConfig = this.profileNavigationTabConfig.transform(),
        friendsNavigationTabConfig = this.friendsNavigationTabConfig.transform(),
        chatNavigationTabConfig = this.chatNavigationTabConfig.transform()
    )
}

internal fun NavigationTabConfigDto?.transform(): NavigationTabConfig {
    return NavigationTabConfig(this?.enabled ?: false)
}

internal fun SignUpConfigDto.transform(): SignUpConfig {
    return SignUpConfig(
        if (this.termsOfService.isNullOrEmpty()) null else this.termsOfService,
        if (this.privacyPolicy.isNullOrEmpty()) null else this.privacyPolicy,
        SignUpMessages().apply {
            putAll(this@transform.signUpMessages.map { it.key to it.value.transform() })
        }
    )
}

internal fun SignUpMessagesConfigDto.transform(): SignUpMessagesConfig {
    return SignUpMessagesConfig(
        leaderboardBanner = leaderboardBanner,
        settingsTab = settingsTab,
        profileTab = profileTab,
        friendsTab = friendsTab,
        buffInfoPill = buffInfoPill,
        reactionsTab = reactionsTab
    )
}