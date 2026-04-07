package com.buffup.sdk.data.api.models

import com.buffup.sdk.models.Metadata
import com.google.gson.annotations.SerializedName

internal class MetadataResponse(
    @SerializedName("previous") val previous: String?,
    @SerializedName("next") val next: String?
)

internal fun MetadataResponse.toDomainModel() = Metadata(
    previous = previous,
    next = next
)
