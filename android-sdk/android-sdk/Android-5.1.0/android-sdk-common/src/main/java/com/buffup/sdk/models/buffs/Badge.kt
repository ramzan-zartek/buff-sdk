package com.buffup.sdk.models.buffs

internal data class Badge(
    val prefix: ColoredText? = null,
    val suffix: ColoredText? = null,
    val badgeType: BadgeType = BadgeType.DEFAULT
)

internal enum class BadgeType {
    DEFAULT, SIGN_IN;
}
