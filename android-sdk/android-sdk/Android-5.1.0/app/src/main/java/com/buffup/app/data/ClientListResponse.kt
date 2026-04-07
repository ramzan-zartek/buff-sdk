package com.buffup.app.data

import com.google.gson.annotations.SerializedName

data class ClientListResponse(
    @SerializedName("accounts")
    val accounts: List<String>
)