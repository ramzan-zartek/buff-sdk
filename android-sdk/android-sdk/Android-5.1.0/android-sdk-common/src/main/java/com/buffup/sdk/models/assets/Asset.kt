package com.buffup.sdk.models.assets

data class Asset(
    val id: String,
    val url: String
) {

    companion object {
        val empty = Asset("", "")
    }
}
