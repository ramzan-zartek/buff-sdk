package com.buffup.sdk.data.api.models.group

import com.buffup.sdk.models.leaderboard.StandingType
import com.buffup.sdk.models.leaderboard.StandingUser
import com.google.gson.annotations.SerializedName

internal data class UserGroupLeaderboardResponse(
    @SerializedName("user") val groupUser: GroupUser
)

internal fun UserGroupLeaderboardResponse.mapToStandings(
    groupId: String,
    leaderBoardId: String
): List<StandingUser> {
    val currentUser = groupUser.id
    return groupUser.friendGroups.find {
        it.id == groupId
    }?.groupLeaderboard?.standings?.map { leaderboardUser ->
        StandingUser(
            currentUser = leaderboardUser.user.id == currentUser,
            leaderboardId = leaderBoardId,
            avatarURL = leaderboardUser.user.profilePicture,
            displayName = leaderboardUser.user.displayName,
            id = leaderboardUser.user.id,
            standing = StandingType.Ranked(
                points = leaderboardUser.points,
                rank = leaderboardUser.rank,
                position = leaderboardUser.position
            ),
            entityId = leaderboardUser.user.id
        )
    } ?: emptyList()
}
