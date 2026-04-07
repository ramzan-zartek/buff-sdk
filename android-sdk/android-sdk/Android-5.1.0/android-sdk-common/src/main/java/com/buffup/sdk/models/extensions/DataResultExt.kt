package com.buffup.sdk.models.extensions

import com.buffup.sdk.models.BuffError
import com.buffup.sdk.models.CompletableDataResult

internal val CompletableDataResult.Failure.reason: Throwable?
    get() = if (error is BuffError.SignInSdkError) error.error
    else error.cause
