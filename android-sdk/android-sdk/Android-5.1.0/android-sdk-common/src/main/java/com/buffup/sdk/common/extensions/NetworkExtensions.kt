package com.buffup.sdk.common.extensions

import com.buffup.sdk.data.api.models.ApiError
import com.google.gson.Gson
import okhttp3.Request
import okhttp3.Response
import retrofit2.HttpException
import retrofit2.Invocation

internal fun <T : Annotation> Request.hasAnnotation(annotation: Class<out T>): Boolean =
    tag(Invocation::class.java)?.method()?.getAnnotation(annotation) != null

internal fun Response.tryAsApiError(gson: Gson) = try {
    gson.fromJson(body?.string(), ApiError::class.java)
} catch (error: Throwable) {
    null
}

internal fun retrofit2.Response<Unit>.tryAsApiError(gson: Gson) = try {
    gson.fromJson(errorBody()?.string(), ApiError::class.java)
} catch (error: Throwable) {
    null
}

internal fun Throwable.tryAsApiError(gson: Gson): Throwable {
    if (this is HttpException) {
        try {
            return gson.fromJson(response()?.errorBody()?.string(), ApiError::class.java)
        } catch (error: Throwable) {
            throw this
        }
    } else {
        throw this
    }
}
