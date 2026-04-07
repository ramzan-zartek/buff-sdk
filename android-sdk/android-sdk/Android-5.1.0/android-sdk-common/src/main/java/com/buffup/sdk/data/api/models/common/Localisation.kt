package com.buffup.sdk.data.api.models.common

import com.buffup.sdk.models.common.Language

internal interface Localisation {
    val language: Language
    val text: String
    val imageUrl: String?
    val imageAltText: String?
    val linkTarget: String?
}
