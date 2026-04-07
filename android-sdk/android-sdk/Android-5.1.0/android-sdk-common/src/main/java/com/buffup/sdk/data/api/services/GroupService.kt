package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.group.*
import retrofit2.Response
import retrofit2.http.*

internal interface GroupService {

    @UserAuthHeader
    @GET("friend-groups")
    suspend fun getGroups(
        @Query("userId", encoded = true) userid: String,
    ): GroupsPaginatedDataResponse

    @UserAuthHeader
    @GET("friend-groups/{id}/members")
    suspend fun getGroupMembers(
        @Path("id") groupId: String
    ): GroupsPaginatedMembersResponse

    @UserAuthHeader
    @GET("friend-groups/{id}")
    suspend fun getGroup(
        @Path("id") groupId: String
    ): GroupResponse

    @UserAuthHeader
    @GET("friend-groups/code/{code}")
    suspend fun getGroupFromCode(
        @Path("code") code: String,
    ): GroupInformation

    @UserAuthHeader
    @POST("friend-groups")
    suspend fun createGroup(): GroupResponse

    @UserAuthHeader
    @POST("friend-groups/join")
    suspend fun joinGroup(
        @Body code: InviteCode,
    ): GroupResponse

    @UserAuthHeader
    @POST("friend-groups/{id}/rotate-code")
    suspend fun refreshGroupCode(@Path("id") groupId: String): GroupResponse

    @UserAuthHeader
    @PUT("friend-groups/{id}/locked")
    suspend fun changeGroupLockStatus(
        @Path("id") groupId: String,
        @Body body: LockGroupRequest
    ): GroupResponse

    @UserAuthHeader
    @DELETE("friend-groups/{id}")
    suspend fun deleteGroup(@Path("id") groupId: String): Response<Unit>

    @UserAuthHeader
    @POST("friend-groups/{id}/leave")
    suspend fun leaveGroup(@Path("id") groupId: String): Response<Unit>

    @UserAuthHeader
    @POST("friend-groups/pubnub/token-exchange")
    suspend fun exchangeChatToken(): ChatToken

    @UserAuthHeader
    @DELETE("friend-groups/{id}/members/{userId}")
    suspend fun kickMemberFromGroup(
        @Path("id") groupId: String,
        @Path("userId") userid: String,
        @Query("ban") ban: Boolean = false
    ): GroupResponse

    companion object {
        private const val DEFAULT_SIZE = 6
        private const val DEFAULT_PAGE = 1
    }
}
