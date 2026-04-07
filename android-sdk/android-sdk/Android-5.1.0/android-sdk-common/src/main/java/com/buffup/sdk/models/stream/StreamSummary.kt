package com.buffup.sdk.models.stream

data class StreamSummary(
    val createdAt: Long,
    val updatedAt: Long?,
    val deletedAt: Long?,
    val endedAt: Long?,
    val liveAt: Long,
    val publishedAt: Long?,
    val id: String,
    val title: String,
    val streamSourceId: String?,
    val gameIds: List<String>,
    val screenId: String? = null,
    val isSecondScreen: Boolean = false,
    val qrContent: String? = null
)
