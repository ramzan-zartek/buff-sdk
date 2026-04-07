package com.buffup.sdk.data.api.models.voteable

import com.google.gson.annotations.SerializedName

internal data class VoteableAnswer(
    @SerializedName("correct") val correct: Boolean,
    @SerializedName("id") val id: String,
    @SerializedName("localisations") val localisations: List<LocalisationTextColored>,
    @SerializedName("paymentOptions") val paymentOptions: List<PaymentOption>,
    @SerializedName("points") val points: Int,
)
