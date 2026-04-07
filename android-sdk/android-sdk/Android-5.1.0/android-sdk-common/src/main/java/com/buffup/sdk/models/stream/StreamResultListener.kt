package com.buffup.sdk.models.stream

import timber.log.Timber

interface StreamResultListener {

    fun onError(t: Throwable?)

    fun onSuccess(data: StreamSummary)

    companion object {
        fun defaultOnStartStreamListener(): StreamResultListener = object : StreamResultListener {

            override fun onError(t: Throwable?) {
                Timber.e(t)
            }

            override fun onSuccess(data: StreamSummary) {
                Timber.v("Stream: ${data.id} initialized successfully")
            }
        }
    }
}
