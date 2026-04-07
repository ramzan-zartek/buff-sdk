package com.buffup.sdk.data.api.models.heartbeat

import com.google.gson.annotations.SerializedName

data class HeartbeatRequestDto(
    @SerializedName("streamID")
    val streamId: String,
    @SerializedName("device")
    val device: DeviceDescriptorDto,
    @SerializedName("loggedIn")
    val loggedIn: Boolean,
    @SerializedName("sdkVersion")
    val sdkVersion: String,
    @SerializedName("operatingSystem")
    val operationSystemDescriptorDto: OperationSystemDescriptorDto,
    @SerializedName("timezoneOffset")
    val timezoneOffset: Int,
    @SerializedName("platform")
    val platform: String
)

data class DeviceDescriptorDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String?
)

data class OperationSystemDescriptorDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("version")
    val version: String,
    @SerializedName("language")
    val language: String,
    @SerializedName("locale")
    val locale: String,
)
