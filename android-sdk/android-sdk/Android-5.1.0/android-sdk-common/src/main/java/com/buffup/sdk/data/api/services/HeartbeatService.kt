package com.buffup.sdk.data.api.services

import com.buffup.sdk.data.api.models.heartbeat.HeartbeatRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

internal interface HeartbeatService {

    @POST("/activity/heartbeat")
    suspend fun heartbeat(@Body heartbeatRequestDto: HeartbeatRequestDto)

}