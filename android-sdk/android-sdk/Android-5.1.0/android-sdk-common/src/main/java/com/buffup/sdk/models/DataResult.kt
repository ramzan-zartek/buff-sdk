package com.buffup.sdk.models

import com.buffup.sdk.data.api.models.ApiError

internal sealed class DataResult<out T> {
    class Success<T>(val data: T) : DataResult<T>()
    class Failure(val error: Throwable) : DataResult<Nothing>() {
        fun getMessage(): String? {
            return if (error is ApiError) {
                error.error.replaceFirstChar { it.uppercase() }
            } else error.message
        }
    }

    fun getOrNull(): T? =
        when (this) {
            is Success -> this.data
            else -> null
        }

    fun errorMessageOrNull(): String? =
        when (this) {
            is Failure -> this.getMessage()
            else -> null
        }
}

internal sealed class CompletableDataResult {
    object Success : CompletableDataResult()
    class Failure(val error: Throwable) : CompletableDataResult() {
        fun getMessage(): String? {
            return if (error is ApiError) {
                error.error.replaceFirstChar { it.uppercase() }
            } else error.message
        }
    }
}
