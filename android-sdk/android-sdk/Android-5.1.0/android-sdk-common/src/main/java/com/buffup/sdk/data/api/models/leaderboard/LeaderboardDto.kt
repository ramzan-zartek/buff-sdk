package com.buffup.sdk.data.api.models.leaderboard

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

internal data class LeaderboardDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("content")
    val content: JsonObject,
    @SerializedName("paymentOptions")
    val paymentOptions: List<PaymentOptionDto>?,
    @SerializedName("paymentRequired")
    val paymentRequired: Boolean?
)

internal data class LeaderboardContentDto(
    @SerializedName("title")
    val title: String,
    @SerializedName("banner")
    val banner: BannerContentDto?
)

internal data class BannerContentDto(
    @SerializedName("text")
    val text: String? = null,
    @SerializedName("imageUrl")
    val imageUrl: String? = null,
    @SerializedName("imageAltText")
    val imageAltText: String? = null,
    @SerializedName("linkTarget")
    val linkTarget: String? = null
)

internal data class PaymentOptionDto(
    @SerializedName("currency")
    val currency: String? = null,
    @SerializedName("cost")
    val cost: Int? = null,
    @SerializedName("availableUntil")
    val availableUntil: String? = null
)