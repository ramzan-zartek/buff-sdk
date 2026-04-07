package com.buffup.sdk.data.api.models.globalchat

import com.google.gson.annotations.SerializedName

data class GlobalChatConfigDto(
    @SerializedName("enabled")
    val enabled: Boolean,
    @SerializedName("name")
    val name: String,
    @SerializedName("pubnub")
    val channelData: ChannelDataDto,
    @SerializedName("slowMode")
    val slowMode: Int?,
    @SerializedName("visible")
    val visible: Boolean
)

data class ChannelDataDto(
    @SerializedName("chat")
    val channelName: String,
    @SerializedName("pubKey")
    val pubKey: String,
    @SerializedName("subKey")
    val subKey: String
)