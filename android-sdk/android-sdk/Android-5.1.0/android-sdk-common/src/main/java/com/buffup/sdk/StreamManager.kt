package com.buffup.sdk

import com.buffup.sdk.models.stream.StreamResultListener

interface StreamManager {
    /**
     * Starts Buff stream. One of these two is required: streamId, externalId
     *
     * @param streamId stream ID
     * @param externalId external ID
     * @param listener StreamResultListener
     */
    fun start(
        streamId: String? = null,
        externalId: String? = null,
        listener: StreamResultListener = StreamResultListener.defaultOnStartStreamListener()
    )

    /**
     * Starts the stream based on scanned QR code content
     *
     * @param qrContent Text scanned from QR code
     * @param listener StreamResultListener
     */
    fun startWithQrContent(
        qrContent: String,
        listener: StreamResultListener = StreamResultListener.defaultOnStartStreamListener()
    )

    /**
     * Updates the stream on the fly. One of these two is required: streamId, externalId
     *
     * @param streamId stream ID
     * @param externalId external ID
     * @param listener StreamResultListener
     */
    fun update(
        streamId: String? = null,
        externalId: String? = null,
        listener: StreamResultListener = StreamResultListener.defaultOnStartStreamListener()
    )
}