package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.auth.SignInTokenResponse
import com.buffup.sdk.data.api.models.globalchat.GlobalChatConfigDto
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface GlobalChatService {

    @UserAuthHeader
    @GET("/streams/{streamId}/chat")
    suspend fun getChatConfig(@Path("streamId") streamId: String): GlobalChatConfigDto

    @UserAuthHeader
    @POST("/streams/{streamId}/chat/token-exchange")
    suspend fun exchangeToken(@Path("streamId") streamId: String): SignInTokenResponse

    @UserAuthHeader
    @DELETE("/streams/{streamId}/chat/messages/{messageTimetoken}")
    suspend fun deleteMessage(@Path("streamId") streamId: String, @Path("messageTimetoken") messageTimetoken: Long): Response<Unit>
}