package com.buffup.sdk.data.api.models.globalchat

import com.google.gson.annotations.SerializedName

internal data class PinnedMessageDto(
    @SerializedName("pinnedMessageTimetoken")
    val pinnedMessageTimetoken: Long?
)