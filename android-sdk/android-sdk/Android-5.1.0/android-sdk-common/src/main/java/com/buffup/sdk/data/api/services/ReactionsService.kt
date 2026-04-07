package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.reactions.ReactionsConfigDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface ReactionsService {

    @UserAuthHeader
    @GET("/streams/{streamId}/reactions")
    suspend fun getReactions(@Path("streamId") streamId: String): ReactionsConfigDto

    @UserAuthHeader
    @POST("/streams/{streamId}/reactions/send")
    suspend fun sendReaction(@Path("streamId") streamId: String, @Body reactionIds: List<String>): Response<Unit>
}