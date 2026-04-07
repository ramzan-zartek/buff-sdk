package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.leaderboard.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface LeaderBoardService {

    @UserAuthHeader
    @GET("streams/{streamId}/leaderboards")
    suspend fun getLeaderboards(
        @Path("streamId") streamId: String
    ): List<LeaderboardDto>

    @UserAuthHeader
    @GET("streams/{streamId}/leaderboards/{leaderboardId}")
    suspend fun getLeaderBoard(
        @Path("streamId") streamId: String,
        @Path("leaderboardId") leaderboardId: String
    ): LeaderboardDto

    @UserAuthHeader
    @GET("streams/{streamId}/leaderboards/{leaderboardId}/standings")
    suspend fun getLeaderBoardStandings(
        @Path("streamId") streamId: String,
        @Path("leaderboardId") leaderboardId: String,
        @Query("friendgroup") groupId: String?
    ): List<LeaderboardStandingDto>

    @UserAuthHeader
    @GET("streams/{streamId}/leaderboards/{leaderboardId}/standings/{userId}")
    suspend fun getStandingForUser(
        @Path("streamId") streamId: String,
        @Path("leaderboardId") leaderboardId: String,
        @Path("userId") userId: String,
        @Query("friendgroup") groupId: String?
    ): LeaderboardStandingDto
}
