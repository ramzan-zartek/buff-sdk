package com.buffup.sdk.data.repositories.stream

import com.buffup.sdk.data.api.models.stream.StreamResult
import com.buffup.sdk.models.stream.StreamListResultListener
import com.buffup.sdk.models.stream.StreamResultListener
import kotlinx.coroutines.*

class StreamProvider(
    private val streamRepository: StreamRepository,
    private val workDispatcher: CoroutineDispatcher
) {

    fun getStreamList(
        page: Int? = null,
        size: Int? = 50,
        streamListResultListener: StreamListResultListener
    ) =
        GlobalScope.launch(Dispatchers.Main) {
            when (val result =
                withContext(workDispatcher) { streamRepository.getStreamSummaryList(page, size) }) {
                is StreamResult.Success -> streamListResultListener.onSuccess(result.data)
                is StreamResult.Failure -> streamListResultListener.onError(result.error)
            }
        }

    fun getStream(streamId: String, streamResultListener: StreamResultListener) =
        GlobalScope.launch(Dispatchers.Main) {
            when (val result =
                withContext(workDispatcher) { streamRepository.getStreamSummary(streamId) }) {
                is StreamResult.Success -> streamResultListener.onSuccess(result.data)
                is StreamResult.Failure -> streamResultListener.onError(result.error)
            }
        }

    fun getFilteredStreamList(
        streamTitle: String? = null,
        providerId: String? = null,
        page: Int? = null,
        size: Int? = null,
        streamListResultListener: StreamListResultListener
    ) =
        GlobalScope.launch(Dispatchers.Main) {
            when (val result =
                withContext(workDispatcher) {
                    streamRepository.getFilteredStreamList(
                        streamTitle,
                        providerId,
                        page,
                        size
                    )
                }) {
                is StreamResult.Success -> streamListResultListener.onSuccess(result.data)
                is StreamResult.Failure -> streamListResultListener.onError(result.error)
            }
        }
}
