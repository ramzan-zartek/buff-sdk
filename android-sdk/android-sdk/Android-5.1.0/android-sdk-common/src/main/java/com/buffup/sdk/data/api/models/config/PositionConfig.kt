package com.buffup.sdk.data.api.models.config

import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.google.gson.annotations.SerializedName

data class PositionConfig(
    @SerializedName("platform")
    val platform: String,
    @SerializedName("orientationLandscape")
    val landscapePositionConfigData: PositionConfigData?,
    @SerializedName("orientationPortrait")
    val portraitPositionConfigData: PositionConfigData?,
    @SerializedName("draggableLeaderboard")
    val isLeaderboardDraggable: Boolean
)

data class PositionConfigData(
    @SerializedName("voteable")
    val votablePositionConfig: ComponentPositionConfig,
    @SerializedName("leaderboard")
    val leaderboardPositionConfig: ComponentPositionConfig
)

data class ComponentPositionConfig(
    @SerializedName("hAlign")
    val horizontalAlignment: HorizontalAlignment,
    @SerializedName("vAlign")
    val verticalAlignment: VerticalAlignment,
    @SerializedName("hOffset")
    val horizontalOffset: Float,
    @SerializedName("vOffset")
    val verticalOffset: Float
)

data class OrientationComponentPositionConfig(
    @SerializedName("landscape")
    val landscape: ComponentPositionConfig?,
    @SerializedName("portrait")
    val portrait: ComponentPositionConfig?
)
