package com.buffup.sdk.models

sealed class BuffError : Throwable() {

    object SdkNotInitialised : BuffError()
    object StreamFetchError : BuffError()
    object StreamNotFound : BuffError()
    object UserTokenExpired : BuffError()
    object StreamParametersError : BuffError()
    object InvalidQrError : BuffError()

    class SignInSdkError(val error: Throwable) : BuffError()
    class SignInUserError(val error: Throwable) : BuffError()
    class SignUpUserError(val error: Throwable) : BuffError()
}
