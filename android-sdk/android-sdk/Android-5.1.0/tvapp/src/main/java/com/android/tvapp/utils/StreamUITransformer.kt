package com.android.tvapp.utils

import com.android.tvapp.model.StreamFinished
import com.android.tvapp.model.StreamFuture
import com.android.tvapp.model.StreamLive
import com.android.tvapp.model.StreamState
import com.buffup.sdk.common.extensions.isVOD
import com.buffup.sdk.models.stream.StreamSummary

class StreamUITransformer {

    fun convertToStreamState(stream: StreamSummary): StreamState {
        val currentTime = System.currentTimeMillis()
        return when {
            stream.isVOD() -> toStreamFinished(stream)
            else -> toStreamLive(stream)
        }
    }

    private fun toStreamFinished(stream: StreamSummary) = StreamFinished(
        id = stream.id,
        title = stream.title,
        description = "",
        imageURL = null,
        logoImageURL = null,
        videoURL = "",
        useLocalFile = true
    )

    private fun toStreamFuture(stream: StreamSummary) = StreamFuture(
        id = stream.id,
        title = stream.title,
        description = "",
        imageURL = null,
        logoImageURL = null,
        videoURL = "",
        useLocalFile = true
    )

    private fun toStreamLive(stream: StreamSummary) = StreamLive(
        id = stream.id,
        title = stream.title,
        description = "",
        imageURL = null,
        logoImageURL = null,
        videoURL = "",
        useLocalFile = true
    )
}
