package com.buffup.sdk.models

internal sealed class ViewResult<out T> {

    class Content<T>(val content: T) : ViewResult<T>()
    object Loading : ViewResult<Nothing>()
    class Error(val error: String?) : ViewResult<Nothing>()
}

internal sealed class CompletableViewResult {

    object Success : CompletableViewResult()
    object Loading : CompletableViewResult()
    class Error(val error: Throwable? = null) : CompletableViewResult()
}

internal sealed class SimpleViewResult<out SuccessType, out ErrorType> {

    class Success<SuccessType>(val data: SuccessType) : SimpleViewResult<SuccessType, Nothing>()
    class Error<ErrorType>(val error: ErrorType?) : SimpleViewResult<Nothing, ErrorType>()
}
