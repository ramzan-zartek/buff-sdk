package com.buffup.sdk.data.api.models.leaderboard

import com.buffup.sdk.data.api.models.account.StandingUserAccount
import com.buffup.sdk.data.api.models.stream.Pagination
import com.buffup.sdk.models.leaderboard.Leaderboard
import com.buffup.sdk.models.leaderboard.StandingType
import com.buffup.sdk.models.leaderboard.StandingUser
import com.google.gson.annotations.SerializedName

internal data class LeaderBoardResponse(
    @SerializedName("leaderboard") val leaderboard: Leaderboard,
)

internal data class LeaderBoardStandingsResponse(
    @SerializedName("standings") val standings: List<LeaderBoardStanding>,
    @SerializedName("pagination") val pagination: Pagination
)

internal fun List<LeaderboardStandingDto>.toDomainModel(
    leaderboardUserMap: Map<String, StandingUserAccount>,
    userId: String,
    leaderboardId: String
): List<StandingUser> {
    val users = mutableListOf<StandingUser>()
    this.mapTo(users) { standing ->
        val account = leaderboardUserMap[standing.userId] ?: StandingUserAccount()
        return@mapTo StandingUser(
            currentUser = standing.userId == userId,
            leaderboardId = leaderboardId,
            entityId = standing.userId,
            standing = standing.method.toDomainModel(
                Standing(
                    rank = standing.rank,
                    position = standing.position,
                    totalPoints = standing.points,
                    score = standing.percentile
                )
            ),
            id = account.id,
            opaqueID = account.opaqueID,
            passportID = account.passportID,
            email = account.email,
            displayName = account.displayName,
            firstName = account.firstName ?: "",
            lastName = account.lastName ?: "",
            country = account.country,
            avatarURL = account.profilePicture,
        )
    }
    return users.sortedByDescending { user ->
        (user.standing as? StandingType.Ranked)?.points ?: 0
    }
}

internal fun List<LeaderBoardStanding>.toDomainModel(
    leaderboardUserMap: Map<String, StandingUserAccount>,
    userId: String,
): List<StandingUser> {
    val users = mutableListOf<StandingUser>()
    this.mapTo(users) { standing ->
        val account = leaderboardUserMap[standing.entityId] ?: StandingUserAccount()
        return@mapTo StandingUser(
            currentUser = standing.entityId == userId,
            leaderboardId = standing.leaderboardId,
            entityId = standing.entityId,
            standing = standing.standingMethod.toDomainModel(standing.standing),
            id = account.id,
            opaqueID = account.opaqueID,
            passportID = account.passportID,
            email = account.email,
            displayName = account.displayName,
            firstName = account.firstName ?: "",
            lastName = account.lastName ?: "",
            country = account.country,
            avatarURL = account.profilePicture,
        )
    }
    return users.sortedByDescending { user ->
        (user.standing as? StandingType.Ranked)?.points ?: 0
    }
}

internal fun StandingMethod.toDomainModel(
    standing: Standing
): StandingType {
    return when (this) {
        StandingMethod.NOT_PRESENT -> {
            StandingType.NotPresent
        }
        StandingMethod.RANKED -> {
            StandingType.Ranked(standing.rank!!, standing.position!!, standing.totalPoints ?: 0)
        }
        StandingMethod.PERCENTILE -> {
            StandingType.Percentile(standing.totalPoints!!, standing.score!!)
        }
        StandingMethod.REQUIRES_PAYMENT -> {
            StandingType.NotPresent
        }
    }
}
