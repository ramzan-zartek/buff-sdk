// package com.buffup.sdk.services
//
// import com.buffup.sdk.data.api.deserializers.DateTimeDeserializer
// import com.buffup.sdk.data.api.services.StreamService
// import com.buffup.util.CoroutineTestRule
// import com.buffup.util.FileUtils
// import com.google.gson.GsonBuilder
// import kotlinx.coroutines.runBlocking
// import okhttp3.OkHttpClient
// import okhttp3.mockwebserver.MockResponse
// import okhttp3.mockwebserver.MockWebServer
// import org.joda.time.DateTime
// import org.junit.*
// import retrofit2.Retrofit
// import retrofit2.converter.gson.GsonConverterFactory
// import java.net.HttpURLConnection
//
// internal class StreamServiceTest {
//    private var mockWebServer = MockWebServer()
//    private lateinit var streamService: StreamService
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun setup() {
//        mockWebServer.start()
//
//        streamService = Retrofit.Builder()
//            .baseUrl(mockWebServer.url("/"))
//            .addConverterFactory(
//                GsonConverterFactory.create(
//                    GsonBuilder()
//                        .registerTypeAdapter(DateTime::class.java, DateTimeDeserializer()).create()
//                )
//            )
//            .client(OkHttpClient())
//            .build()
//            .create(StreamService::class.java)
//    }
//
//    @After
//    fun teardown() {
//        mockWebServer.shutdown()
//    }
//
//    @Test
//    fun `getStreams should return list of streams`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("streamsResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = streamService.getStreams(0, 0)
//
//            Assert.assertTrue(
//                result.data?.size == 1 &&
//                        result.data[0].title == "testTitle" &&
//                        result.data[0].description == "testDescription" &&
//                        result.data[0].logo == "logo" &&
//                        result.data[0].background?.first() == "background"
//            )
//        }
//    }
//
//    @Test
//    fun `getStreamDetails should return stream`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("streamDetailsResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = streamService.getStreamDetails(0)
//
//            Assert.assertTrue(
//                result.data?.title == "testTitle" &&
//                        result.data.description == "testDescription" &&
//                        result.data.logo == "logo" &&
//                        result.data.background?.first() == "background"
//            )
//        }
//    }
//
//    @Test
//    fun `getFilteredStreams should return list of streams`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("streamsResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = streamService.getFilteredStreams(streamTitle = "", providerId = "", page = 0, size = 0)
//
//            Assert.assertTrue(
//                result.data?.size == 1 &&
//                        result.data[0].title == "testTitle" &&
//                        result.data[0].description == "testDescription" &&
//                        result.data[0].logo == "logo" &&
//                        result.data[0].background?.first() == "background"
//            )
//        }
//    }
// }
