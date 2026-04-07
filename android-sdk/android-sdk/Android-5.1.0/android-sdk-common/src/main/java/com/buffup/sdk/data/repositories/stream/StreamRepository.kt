package com.buffup.sdk.data.repositories.stream

import com.buffup.sdk.data.api.models.stream.StreamResult
import com.buffup.sdk.data.api.models.util.toDomainModel
import com.buffup.sdk.data.api.models.util.toSummaryDomainModel
import com.buffup.sdk.data.api.services.StreamService
import com.buffup.sdk.models.stream.Stream
import com.buffup.sdk.models.stream.StreamList
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.stream.StreamSummaryList
import timber.log.Timber

interface StreamRepository {

    suspend fun getStreamList(page: Int?, size: Int?): StreamResult<StreamList>

    suspend fun getStreamSummaryList(page: Int?, size: Int?): StreamResult<StreamSummaryList>

    suspend fun getFilteredStreamList(title: String?, providerId: String?, page: Int?, size: Int?):
            StreamResult<StreamSummaryList>

    suspend fun getStream(streamId: String): StreamResult<Stream>

    suspend fun getStreamSummary(streamId: String): StreamResult<StreamSummary>
}

internal class StreamRepositoryImpl(
    private val streamService: StreamService,
) : StreamRepository {

    override suspend fun getStreamList(page: Int?, size: Int?): StreamResult<StreamList> =
        try {
            val response = streamService.getStreams(page, size)
            val streamList = response.toDomainModel()
            StreamResult.Success(streamList)
        } catch (error: Throwable) {
            Timber.e(error, "Fetch stream list error")
            StreamResult.Failure(error)
        }

    override suspend fun getStreamSummaryList(
        page: Int?,
        size: Int?
    ): StreamResult<StreamSummaryList> =
        try {
            val response = streamService.getStreams(page, size)
            val streamList = response.toSummaryDomainModel()
            StreamResult.Success(streamList)
        } catch (error: Throwable) {
            Timber.e(error, "Fetch stream list error")
            StreamResult.Failure(error)
        }

    override suspend fun getStream(streamId: String): StreamResult<Stream> =
        try {
            val response = streamService.getStreamDetails(streamId)
            val stream = response.stream.toDomainModel()
            StreamResult.Success(stream)
        } catch (error: Throwable) {
            Timber.e(error, "Fetch stream error")
            StreamResult.Failure(error)
        }

    override suspend fun getStreamSummary(streamId: String): StreamResult<StreamSummary> =
        try {
            val response = streamService.getStreamDetails(streamId)
            val stream = response.stream.toSummaryDomainModel()
            StreamResult.Success(stream)
        } catch (error: Throwable) {
            Timber.e(error, "Fetch stream error")
            StreamResult.Failure(error)
        }

    override suspend fun getFilteredStreamList(
        title: String?,
        providerId: String?,
        page: Int?,
        size: Int?
    ): StreamResult<StreamSummaryList> =
        try {
            val queryParam = "source_id:$providerId"
            val response = streamService.getFilteredStreams(title, queryParam, page, size)
            val streamList = response.toSummaryDomainModel()
            StreamResult.Success(streamList)
        } catch (error: Throwable) {
            Timber.e(error, "Fetch stream list error")
            StreamResult.Failure(error)
        }
}
