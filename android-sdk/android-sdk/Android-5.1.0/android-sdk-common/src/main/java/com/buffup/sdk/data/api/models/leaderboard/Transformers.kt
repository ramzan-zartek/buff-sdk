package com.buffup.sdk.data.api.models.leaderboard

import com.buffup.sdk.domain.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

internal fun LeaderboardDto.toDomainModel(gson: Gson): LeaderboardEntity {
    val listType = object : TypeToken<ArrayList<String>>() {}.type
    val languages: List<String> = try {
        gson.fromJson(content.getAsJsonArray("languages"), listType)
    } catch (ignored: Exception) {
        emptyList()
    }
    val dataMap = mutableMapOf<String, LeaderboardContentEntity>()
    languages.forEach { language ->
        val bannerContent: LeaderboardContentDto? = try {
            gson.fromJson(content.getAsJsonObject(language), LeaderboardContentDto::class.java)
        } catch (ignored: Exception) {
            null
        }
        bannerContent?.let { dataMap[language] = it.toDomainModel() }
    }
    return LeaderboardEntity(
        id,
        name,
        dataMap,
        paymentOptions?.map { it.toDomainModel() } ?: emptyList(),
        paymentRequired = this.paymentRequired ?: false
    )
}

internal fun LeaderboardContentDto.toDomainModel(): LeaderboardContentEntity {
    return LeaderboardContentEntity(
        title = this.title,
        bannerContent = this.banner?.toDomainModel()
    )
}

internal fun BannerContentDto.toDomainModel(): BannerContentEntity {
    return BannerContentEntity(
        text = text,
        imageUrl = imageUrl,
        imageAltText = imageAltText,
        linkTarget = linkTarget
    )
}

internal fun PaymentOptionDto.toDomainModel(): PaymentOptionEntity {
    val dateMillis = this.availableUntil?.let { date ->
        val dateFormatWithNanos = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'", Locale.getDefault())
        val dateFormatWithoutNanos = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        if (date.contains('.')) {
            dateFormatWithNanos.parse(date)?.time
        } else {
            dateFormatWithoutNanos.parse(date)?.time
        }
    }
    return PaymentOptionEntity(
        paymentType = if (this.currency == "TWITCH_BITS") {
            PaymentType.TWITCH
        } else {
            PaymentType.UNKNOWN
        },
        cost = this.cost ?: 0,
        availableUntil = dateMillis
    )
}