package com.buffup.sdk.data.api.models.stream

sealed class StreamResult<out T> {
    class Success<T>(val data: T) : StreamResult<T>()
    class Failure(val error: Throwable) : StreamResult<Nothing>()
}
