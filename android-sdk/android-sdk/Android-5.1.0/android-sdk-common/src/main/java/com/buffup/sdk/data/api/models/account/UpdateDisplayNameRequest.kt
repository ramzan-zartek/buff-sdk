package com.buffup.sdk.data.api.models.account

import com.google.gson.annotations.SerializedName

internal data class UpdateDisplayNameRequest(
    @SerializedName("displayName") val displayName: String,
)
