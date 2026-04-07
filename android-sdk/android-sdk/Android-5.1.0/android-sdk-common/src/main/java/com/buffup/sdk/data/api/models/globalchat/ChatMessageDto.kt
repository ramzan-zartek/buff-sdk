package com.buffup.sdk.data.api.models.globalchat

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

internal data class ChatMessageDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("text")
    val text: String?,
    @SerializedName("sender")
    val sender: ChatMessageAuthorDto?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("data")
    val data: JsonElement?,
    @SerializedName("action")
    val action: String?
)

internal data class ChatMessageAuthorDto(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String,
    @SerializedName("profileUrl")
    val profileUrl: String?
)

internal data class BannedUserDataDto(
    @SerializedName("user")
    val id: String?
)
