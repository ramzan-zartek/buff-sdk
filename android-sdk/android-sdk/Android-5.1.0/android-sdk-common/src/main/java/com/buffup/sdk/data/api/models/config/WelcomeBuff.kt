package com.buffup.sdk.data.api.models.config

import com.buffup.sdk.data.api.models.voteable.LocalisationTextColored
import com.buffup.sdk.data.api.models.voteable.LocalisationTextWrapper
import com.buffup.sdk.data.api.models.voteable.PaymentOption
import com.google.gson.annotations.SerializedName

internal data class WelcomeBuffResponse(
    @SerializedName("welcomeBuff")
    val welcomeBuff: WelcomeBuff,
)

internal data class WelcomeBuff(
    @SerializedName("answers")
    val answers: List<WelcomeBuffAnswer>,
    @SerializedName("author")
    val author: LocalisationTextWrapper,
    @SerializedName("displayDurationSeconds")
    val displayDurationSeconds: Int,
    @SerializedName("participationPoints")
    val points: Int,
    @SerializedName("question")
    val question: LocalisationTextWrapper,
    @SerializedName("welcomeBuffId")
    val welcomeBuffId: String,
)

internal data class WelcomeBuffAnswer(
    @SerializedName("correct") val correct: Boolean,
    @SerializedName("id") val id: String?,
    @SerializedName("localisations") val localisations: List<LocalisationTextColored>,
    @SerializedName("paymentOptions") val paymentOptions: List<PaymentOption>,
    @SerializedName("points") val points: Int
)
