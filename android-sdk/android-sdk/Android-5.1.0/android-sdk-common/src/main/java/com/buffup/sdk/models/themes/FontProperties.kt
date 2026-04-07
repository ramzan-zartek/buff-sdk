package com.buffup.sdk.models.themes

internal data class FontProperties(
    val name: String,
    val uri: String,
    val isDefault: Boolean
) {

    companion object {

        fun createDefault(fontWeight: String) = FontProperties(
            name = "OpenSans-$fontWeight",
            uri = "",
            isDefault = true
        )
    }
}
