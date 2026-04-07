package com.buffup.sdk.domain.model

import com.buffup.sdk.common.Constants
import java.util.*

internal data class LeaderboardEntity(
    val id: String,
    val name: String,
    val content: Map<String, LeaderboardContentEntity>,
    val paymentOptions: List<PaymentOptionEntity>,
    val paymentRequired: Boolean
) {
    companion object {
        val empty = LeaderboardEntity(
            id = "",
            name = "",
            content = emptyMap(),
            paymentOptions = emptyList(),
            paymentRequired = false
        )
    }
}

internal data class LeaderboardContentEntity(
    val title: String,
    val bannerContent: BannerContentEntity? = null
)

internal data class BannerContentEntity(
    val text: String? = null,
    val imageUrl: String? = null,
    val imageAltText: String? = null,
    val linkTarget: String? = null
)

internal data class PaymentOptionEntity(
    val paymentType: PaymentType,
    val cost: Int,
    val availableUntil: Long?
)
internal enum class PaymentType {
    TWITCH, UNKNOWN;
}

internal fun LeaderboardEntity.getDisplayTitle(): String? {
    return this.content[Locale.getDefault().language]?.title
        ?: this.content[Constants.Language.Fallback]?.title
}

internal fun LeaderboardEntity.getBannerContent(): BannerContentEntity? {
    return this.content[Locale.getDefault().language]?.bannerContent
        ?: this.content[Constants.Language.Fallback]?.bannerContent
}

internal fun LeaderboardEntity.isFree() = paymentOptions.isEmpty()

internal fun LeaderboardEntity.isVip() = this.isFree().not()

internal fun PaymentOptionEntity.isAvailable() = this.availableUntil?.let { it > System.currentTimeMillis() } ?: false