package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.ThemeData
import com.google.gson.annotations.SerializedName

internal data class ThemeWrapperDto(
    @SerializedName("theme")
    val theme: ThemeDataDto
)

internal fun ThemeWrapperDto.toDomainModel(): ThemeData = theme.toDomainModel()
