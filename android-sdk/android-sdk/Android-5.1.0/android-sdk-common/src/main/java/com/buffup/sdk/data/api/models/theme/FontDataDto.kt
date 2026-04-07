package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.FontData
import com.google.gson.annotations.SerializedName

internal data class FontDataDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("regular")
    val regular: FontPropertiesDto,
    @SerializedName("semiBold")
    val semiBold: FontPropertiesDto,
    @SerializedName("bold")
    val bold: FontPropertiesDto,
)

internal fun FontDataDto.toDomainModel() = FontData(
    name = name,
    regular = regular.toDomainModel(),
    semiBold = semiBold.toDomainModel(),
    bold = bold.toDomainModel(),
    isDefaultFont = name == "Open Sans"
)

internal fun FontData.toDto() = FontDataDto(
    name = name,
    regular = regular.toDto(),
    semiBold = semiBold.toDto(),
    bold = bold.toDto()
)
