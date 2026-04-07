package com.buffup.sdk.models.state

internal data class ProfileSummary(
    val userName: String,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String?,
    val points: Long,
    val rank: Long,
    val totalBuffs: Long,
    val buffsPlayed: Long,
    val buffsCorrect: Long,
    val buffsResolvable: Long,
    val favoriteSport: String,
    val favoriteTeam: String
)
