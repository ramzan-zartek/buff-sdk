package com.buffup.sdk.data.api.services

import com.buffup.sdk.common.Constants.UN_PAGINATED
import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.DataResponse
import com.buffup.sdk.data.api.models.buff.*
import com.buffup.sdk.data.api.models.buff.AnnouncementBuffResponseWrapper
import com.buffup.sdk.data.api.models.buff.BuffVodAnnouncementsListResponse
import com.buffup.sdk.data.api.models.buff.BuffVodListResponse
import com.buffup.sdk.data.api.models.buff.BuffVodVoteablesListResponse
import com.buffup.sdk.data.api.models.buff.VoteableBuffResponseWrapper

import com.buffup.sdk.data.api.models.stream.StreamSummaryResponse
import com.buffup.sdk.data.api.models.voteable.CastVoteRequest
import com.buffup.sdk.data.api.models.voteable.VoteResponseWrapper
import com.buffup.sdk.data.api.models.voteable.VoteableEngagementResponseWrapper
import com.buffup.sdk.data.api.models.voteable.VotesResponseWrapper
import retrofit2.http.*

internal interface BuffService {
    @UserAuthHeader
    @POST("games/{gameId}/voteables/{voteableId}/votes")
    suspend fun castVote(
        @Path("gameId") gameId: String,
        @Path("voteableId") voteableId: String,
        @Body request: CastVoteRequest,
    ): VoteResponseWrapper

    @UserAuthHeader
    @GET("games/{gameId}/announcements/{announcementId}")
    suspend fun getAnnouncement(
        @Path("gameId") gameId: String,
        @Path("announcementId") announcementId: String
    ): AnnouncementBuffResponseWrapper

    @UserAuthHeader
    @GET("games/{gameId}/voteables/{voteableId}")
    suspend fun getVoteable(
        @Path("gameId") gameId: String,
        @Path("voteableId") voteableId: String
    ): VoteableBuffResponseWrapper

    @UserAuthHeader
    @GET("games/{gameId}/voteables/{voteableId}/stats")
    suspend fun getVoteableEngagementStats(
        @Path("gameId") gameId: String,
        @Path("voteableId") voteableId: String,
    ): VoteableEngagementResponseWrapper

    @UserAuthHeader
    @GET("games/{gameId}/votes/{voterId}")
    suspend fun getGameVotes(
        @Path("gameId") gameId: String,
        @Path("voterId") voterId: String,
        @Query("pagination.maxSize") maxSize: Int = UN_PAGINATED,
    ): VotesResponseWrapper

    @UserAuthHeader
    @GET("games/{gameId}/voteables/{voteableId}/votes/{voterId}")
    suspend fun getVote(
        @Path("gameId") gameId: String,
        @Path("voteableId") voteableId: String,
        @Path("voterId") voterId: String,
        @Query("pagination.maxSize") maxSize: Int = UN_PAGINATED,
    ): VoteResponseWrapper

    @UserAuthHeader
    @GET("vods")
    suspend fun getVodId(
        @Query("filter") streamId: String
    ): BuffVodListResponse

    @UserAuthHeader
    @GET("vod/{vodId}/voteables")
    suspend fun getVodVoteables(
        @Path("vodId") vodId: String,
        @Query("filter") visible: String
    ): BuffVodVoteablesListResponse

    @UserAuthHeader
    @GET("vod/{vodId}/announcements")
    suspend fun getVodAnnouncements(
        @Path("vodId") vodId: String,
        @Query("filter") visible: String
    ): BuffVodAnnouncementsListResponse

    @UserAuthHeader
    @GET("streams/{streamId}/summary")
    suspend fun getStreamSummary(@Path("streamId") streamId: String): DataResponse<StreamSummaryResponse>
}
