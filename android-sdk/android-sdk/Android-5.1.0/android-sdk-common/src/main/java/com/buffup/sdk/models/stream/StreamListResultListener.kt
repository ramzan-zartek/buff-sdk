package com.buffup.sdk.models.stream

interface StreamListResultListener {

    fun onError(t: Throwable?)

    fun onSuccess(list: StreamSummaryList)
}
