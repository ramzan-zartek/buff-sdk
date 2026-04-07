package com.buffup.sdk.repository

import com.buffup.sdk.BaseTest
import com.buffup.sdk.common.Constants
import com.google.gson.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

internal abstract class BaseRepositoryTests : BaseTest {
    protected fun getUnknownError() = HttpException(
        Response.error<JsonObject>(
            500,
            "{}".toResponseBody(Constants.Network.APPLICATION_JSON.toMediaType())
        )
    )
}
