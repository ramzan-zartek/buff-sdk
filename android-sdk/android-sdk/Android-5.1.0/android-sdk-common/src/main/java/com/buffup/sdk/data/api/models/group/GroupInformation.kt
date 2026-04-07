package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class GroupInformation(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("owner") val owner: String
)
