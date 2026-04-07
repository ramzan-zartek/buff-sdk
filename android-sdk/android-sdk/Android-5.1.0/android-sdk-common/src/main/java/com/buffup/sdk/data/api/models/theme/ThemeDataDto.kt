package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.ThemeData
import com.google.gson.annotations.SerializedName

internal data class ThemeDataDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("colors")
    val colors: ThemeColorsDto,
    @SerializedName("fonts")
    val fonts: FontsDto
)

internal fun ThemeDataDto.toDomainModel() = ThemeData(
    name = name,
    lightColors = colors.toDomainModel(),
    fonts = fonts.toDomainModel()
)

internal fun ThemeData.toDto() = ThemeDataDto(
    name = name,
    colors = lightColors.toDto(),
    fonts = fonts.toDto()
)
