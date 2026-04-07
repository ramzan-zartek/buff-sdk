package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.Fonts
import com.google.gson.annotations.SerializedName

internal data class FontsDto(
    @SerializedName("font1")
    val font1: FontDataDto,
    @SerializedName("font2")
    val font2: FontDataDto,
)

internal fun FontsDto.toDomainModel() = Fonts(
    font1 = font1.toDomainModel(),
    font2 = font2.toDomainModel()
)

internal fun Fonts.toDto() = FontsDto(
    font1 = font1.toDto(),
    font2 = font2.toDto()
)
