package com.buffup.sdk.data.api.models.voteable

import com.google.gson.annotations.SerializedName

internal data class PaymentOption(
    @SerializedName("cost")
    val cost: String,
    @SerializedName("transactionType")
    val transactionType: String,
)
