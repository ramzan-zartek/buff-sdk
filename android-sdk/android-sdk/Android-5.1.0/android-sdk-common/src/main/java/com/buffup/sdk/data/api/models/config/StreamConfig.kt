package com.buffup.sdk.data.api.models.config

import com.buffup.sdk.BuffSdk
import com.google.gson.annotations.SerializedName

internal data class StreamConfig(
    @SerializedName("streamId")
    val streamId: String,
    @SerializedName("config")
    val config: Config,
    @SerializedName("positionConfig")
    val positionConfigList: ArrayList<PositionConfig>,
    @SerializedName("welcomeBuff")
    val welcomeBuff: WelcomeBuff,
)

internal val StreamConfig.positionConfig: PositionConfig?
    get() {
        var positionConfig: PositionConfig? = null
        if (BuffSdk.isTvMode) {
            positionConfig = getPositionConfigByPlatform("TV_ANDROID")
        }
        return positionConfig ?: getPositionConfigByPlatform("ANDROID")
    }

internal fun StreamConfig.getPositionConfigByPlatform(platform: String): PositionConfig? {
    return positionConfigList.find { position ->
        position.platform.equals(other = platform, ignoreCase = true)
    }
}
