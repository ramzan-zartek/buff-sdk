// package com.buffup.sdk.repository.stream
//
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import com.buffup.sdk.BaseTest
// import com.buffup.sdk.data.api.models.stream.StreamResult
// import com.buffup.sdk.data.repositories.stream.StreamProvider
// import com.buffup.sdk.data.repositories.stream.StreamRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.Metadata
// import com.buffup.sdk.models.stream.Stream
// import com.buffup.sdk.models.stream.StreamList
// import com.buffup.sdk.models.stream.StreamListResultListener
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.argumentCaptor
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.times
// import com.nhaarman.mockitokotlin2.verify
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.runBlocking
// import org.junit.Assert.assertEquals
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.mockito.Mockito
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class StreamProviderTest : BaseTest {
//
//    private val mockStreamRepository = mock<StreamRepository>()
//    private lateinit var streamProvider: StreamProvider
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @get:Rule
//    val instantTaskExecutorRule = InstantTaskExecutorRule()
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
//        streamProvider = StreamProvider(
//            workDispatcher = Dispatchers.Main,
//            streamRepository = mockStreamRepository
//        )
//    }
//
//    @Test
//    fun `get streams should return list of streams, when repository return data success`() {
//        runBlocking {
//
//            val streamList = generateStreamList()
//            val dataListener: StreamListResultListener = mock()
//
//            Mockito.`when`(mockStreamRepository.getStreamList(null, null))
//                .thenReturn(StreamResult.Success(streamList))
//
//            streamProvider.getStreamList(null, null, dataListener)
//
//            argumentCaptor<StreamList>().run {
//                verify(dataListener, times(1)).onSuccess(capture())
//                assertEquals(firstValue, streamList)
//            }
//        }
//    }
//
//    @Test
//    fun `get streams should return error when repository return data fail`() {
//        runBlocking {
//
//            val error = Throwable("")
//            val dataListener: StreamListResultListener = mock()
//
//            Mockito.`when`(mockStreamRepository.getStreamList(null, null))
//                .thenReturn(StreamResult.Failure(error))
//
//            streamProvider.getStreamList(null, null, dataListener)
//
//            argumentCaptor<Throwable>().run {
//                verify(dataListener, times(1)).onError(capture())
//                assertEquals(firstValue, error)
//            }
//        }
//    }
//
//    @Test
//    fun `get filtered streams should return list of streams, when repository return data success`() {
//        runBlocking {
//
//            val streamList = generateStreamList()
//            val dataListener: StreamListResultListener = mock()
//
//            Mockito.`when`(mockStreamRepository.getFilteredStreamList(null, null, null, null))
//                .thenReturn(StreamResult.Success(streamList))
//
//            streamProvider.getFilteredStreamList(null, null, null, null, dataListener)
//
//            argumentCaptor<StreamList>().run {
//                verify(dataListener, times(1)).onSuccess(capture())
//                assertEquals(firstValue, streamList)
//            }
//        }
//    }
//
//    @Test
//    fun `get filtered streams should return error when repository return data fail`() {
//        runBlocking {
//
//            val error = Throwable("")
//            val dataListener: StreamListResultListener = mock()
//
//            Mockito.`when`(mockStreamRepository.getFilteredStreamList(null, null, null, null))
//                .thenReturn(StreamResult.Failure(error))
//
//            streamProvider.getFilteredStreamList(null, null, null, null, dataListener)
//
//            argumentCaptor<Throwable>().run {
//                verify(dataListener, times(1)).onError(capture())
//                assertEquals(firstValue, error)
//            }
//        }
//    }
//
//    private fun generateStreamList() =
//        StreamList(
//            listOf(
//                Stream(
//                    providerId = "providerId",
//                    id = 0,
//                    title = "testTitle",
//                    description = "testDescription",
//                    url = "testUrl",
//                    endedAt = 11,
//                    logo = "logo",
//                    background = listOf("background"),
//                    tags = "",
//                    subtitle = "",
//                    sport = "",
//                    stoppedAt = 0,
//                    livedAt = 0,
//                    liveAt = 0,
//                    clientId = 0,
//                    published = false,
//                    userId = 0,
//                    languages = emptyList()
//                )
//            ),
//            Metadata(null, null)
//        )
// }
