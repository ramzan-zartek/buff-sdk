package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class OnboardRequest(
    @SerializedName("streamId") val streamId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("welcomeBuffId") val welcomeBuffId: String
)

internal data class OnboardResponse(
    @SerializedName("streamId") val streamId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("welcomeBuffPoints") val welcomeBuffPoints: Int
)
