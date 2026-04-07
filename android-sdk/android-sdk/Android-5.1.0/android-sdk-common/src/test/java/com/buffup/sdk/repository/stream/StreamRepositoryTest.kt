// package com.buffup.sdk.repository.stream
//
// import com.buffup.sdk.data.api.models.MetadataResponse
// import com.buffup.sdk.data.api.models.stream.StreamListResponse
// import com.buffup.sdk.data.api.models.stream.StreamResponse
// import com.buffup.sdk.data.api.models.stream.StreamResult
// import com.buffup.sdk.data.api.services.StreamService
// import com.buffup.sdk.data.repositories.stream.StreamRepository
// import com.buffup.sdk.data.repositories.stream.StreamRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.whenever
// import kotlinx.coroutines.runBlocking
// import org.joda.time.DateTime
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class StreamRepositoryTest : BaseRepositoryTests() {
//
//    private val streamService = mock<StreamService>()
//    private lateinit var streamRepository: StreamRepository
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun before() {
//        startKoin {
//            modules(
//                listOf(
//                    commonModule, networkModule, dataModule, viewModelModule
//                )
//            )
//        }
//
//        streamRepository = StreamRepositoryImpl(
//            streamService
//        )
//    }
//
//    @Test
//    fun `get streams should return error on fail fetch stream list`() {
//        runBlocking {
//            whenever(streamRepository.getStreamList(any(), any()))
//                .thenThrow(getUnknownError())
//
//            val result = streamRepository.getStreamList(any(), any())
//
//            assert(result is StreamResult.Failure)
//        }
//    }
//
//    @Test
//    fun `get streams should return stream list`() {
//        runBlocking {
//            val response = getStreamResponse()
//
//            whenever(streamService.getStreams(any(), any()))
//                .thenReturn(response)
//
//            val result = streamRepository.getStreamList(any(), any())
//
//            assert((result as StreamResult.Success).data.data == response.data?.map { it.toDomainModel() })
//        }
//    }
//
//    @Test
//    fun `get filtered streams should return error on fail fetch stream list`() {
//        runBlocking {
//            whenever(streamRepository.getFilteredStreamList(null, null, null, null))
//                .thenThrow(getUnknownError())
//
//            val result = streamRepository.getFilteredStreamList(null, null, null, null)
//
//            assert(result is StreamResult.Failure)
//        }
//    }
//
//    @Test
//    fun `get filtered streams should return stream list`() {
//        runBlocking {
//            val response = getStreamResponse()
//
//            whenever(streamService.getFilteredStreams(null, null, null, null))
//                .thenReturn(response)
//
//            val result = streamRepository.getFilteredStreamList(null, null, null, null)
//
//            assert((result as StreamResult.Success).data.data == response.data?.map { it.toDomainModel() })
//        }
//    }
//
//    private fun getStreamResponse() = StreamListResponse(
//        listOf(
//            StreamResponse(
//                id = 0,
//                clientId = 0,
//                userId = 0,
//                providerId = "providerId",
//                description = "",
//                title = "",
//                url = "",
//                background = null,
//                logo = null,
//                published = true,
//                sport = "",
//                subtitle = "",
//                tags = "",
//                endAt = DateTime.now(),
//                livedAt = DateTime.now(),
//                stoppedAt = null,
//                liveAt = DateTime.now().plusHours(8),
//                languages = listOf(
//                    Language(id = 0, code = "en", title = "English"),
//                    Language(id = 1, code = "pt", title = "Portuguese")
//                )
//            )
//        ),
//        MetadataResponse(null, null)
//    )
// }
