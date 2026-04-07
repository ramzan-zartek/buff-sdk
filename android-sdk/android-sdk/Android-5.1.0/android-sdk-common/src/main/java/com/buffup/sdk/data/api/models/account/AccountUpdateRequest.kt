package com.buffup.sdk.data.api.models.account

import com.google.gson.annotations.SerializedName

internal data class AccountUpdateRequest(
    @SerializedName("username") val username: String? = null,
    @SerializedName("email") val email: String? = null
)
