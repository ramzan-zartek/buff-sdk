package com.buffup.sdk.data.api.models.util

import com.buffup.sdk.data.api.models.stream.Pagination
import com.buffup.sdk.data.api.models.stream.StreamListResponse
import com.buffup.sdk.data.api.models.stream.StreamResponse
import com.buffup.sdk.models.Metadata
import com.buffup.sdk.models.stream.Stream
import com.buffup.sdk.models.stream.StreamList
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.stream.StreamSummaryList

internal fun Pagination.toDomainModel() = Metadata(
    previous = null,
    next = nextPageToken
)

internal fun StreamListResponse.toDomainModel() = StreamList(
    data = this.streams?.map { it.toDomainModel() } ?: emptyList(),
    metadata = this.pagination?.toDomainModel(),
)

internal fun StreamListResponse.toSummaryDomainModel() = StreamSummaryList(
    data = this.streams?.map { it.toSummaryDomainModel() } ?: emptyList(),
    metadata = this.pagination?.toDomainModel(),
)

internal fun StreamResponse.toDomainModel(): Stream = Stream(
    createdAt = createdAt?.millis ?: 0,
    updatedAt = updatedAt?.millis,
    deletedAt = deletedAt?.millis,
    endedAt = endedAt?.millis,
    liveAt = liveAt?.millis ?: 0,
    publishedAt = publishedAt?.millis,
    id = id,
    title = title,
    streamSourceId = streamSources?.web?.getOrNull(0)?.sourceId,
    languages = languages,
    gameIds = gameIds,
)

internal fun StreamResponse.toSummaryDomainModel(): StreamSummary = StreamSummary(
    createdAt = createdAt?.millis ?: 0,
    updatedAt = updatedAt?.millis,
    deletedAt = deletedAt?.millis,
    endedAt = endedAt?.millis,
    liveAt = liveAt?.millis ?: 0,
    publishedAt = publishedAt?.millis,
    id = id,
    title = title,
    streamSourceId = streamSources?.web?.getOrNull(0)?.sourceId,
    gameIds = gameIds,
)
