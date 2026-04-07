package com.buffup.sdk.data.api.models.stream

import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

internal data class StreamResponse(
    @SerializedName("createdAt")
    val createdAt: DateTime?,
    @SerializedName("updatedAt")
    val updatedAt: DateTime?,
    @SerializedName("deletedAt")
    val deletedAt: DateTime?,
    @SerializedName("endedAt")
    val endedAt: DateTime?,
    @SerializedName("liveAt")
    val liveAt: DateTime?,
    @SerializedName("publishedAt")
    val publishedAt: DateTime?,
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("streamSources")
    val streamSources: StreamSourceWrapper?,
    @SerializedName("languages")
    val languages: List<Language>,
    @SerializedName("gameIds")
    val gameIds: List<String>,
)

internal data class StreamSourceWrapper(
    @SerializedName("web")
    val web: List<StreamSource>?
)

internal data class StreamSource(
    @SerializedName("sourceId")
    val sourceId: String?
)
