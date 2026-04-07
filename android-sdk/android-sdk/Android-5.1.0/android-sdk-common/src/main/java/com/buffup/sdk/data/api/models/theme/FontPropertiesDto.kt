package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.FontProperties
import com.google.gson.annotations.SerializedName

internal data class FontPropertiesDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("url")
    val url: String
)

internal fun FontPropertiesDto.toDomainModel() = FontProperties(
    name,
    url,
    isDefault = name.startsWith("OpenSans")
)

internal fun FontProperties.toDto() = FontPropertiesDto(name, uri)
