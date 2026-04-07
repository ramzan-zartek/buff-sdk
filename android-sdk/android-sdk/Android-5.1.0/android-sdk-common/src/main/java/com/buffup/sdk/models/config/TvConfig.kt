package com.buffup.sdk.models.config

internal data class TvConfig(
    val url: String,
    val languages: List<String>,
    val taglines: Map<String, List<String>>
)
