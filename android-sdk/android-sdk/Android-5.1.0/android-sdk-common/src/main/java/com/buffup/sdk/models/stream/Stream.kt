package com.buffup.sdk.models.stream

import com.buffup.sdk.models.common.Language

data class Stream(
    val createdAt: Long,
    val updatedAt: Long?,
    val deletedAt: Long?,
    val endedAt: Long?,
    val liveAt: Long,
    val publishedAt: Long?,
    val id: String,
    val title: String,
    val streamSourceId: String?,
    val languages: List<Language>,
    val gameIds: List<String>,
)
