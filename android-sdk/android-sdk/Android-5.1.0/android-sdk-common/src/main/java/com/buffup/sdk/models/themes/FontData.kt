package com.buffup.sdk.models.themes

internal data class FontData(
    val name: String,
    val regular: FontProperties,
    val semiBold: FontProperties,
    val bold: FontProperties,
    val isDefaultFont: Boolean
)
