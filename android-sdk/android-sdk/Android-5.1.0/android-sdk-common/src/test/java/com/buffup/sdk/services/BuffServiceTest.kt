// package com.buffup.sdk.services
//
// import com.buffup.sdk.data.api.deserializers.DateTimeDeserializer
// import com.buffup.sdk.data.api.services.BuffService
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
// internal class BuffServiceTest {
//    private var mockWebServer = MockWebServer()
//    private lateinit var buffService: BuffService
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun setup() {
//        mockWebServer.start()
//
//        buffService = Retrofit.Builder()
//            .baseUrl(mockWebServer.url("/"))
//            .addConverterFactory(
//                GsonConverterFactory.create(
//                    GsonBuilder()
//                        .registerTypeAdapter(DateTime::class.java, DateTimeDeserializer()).create()
//                )
//            )
//            .client(OkHttpClient())
//            .build()
//            .create(BuffService::class.java)
//    }
//
//    @After
//    fun teardown() {
//        mockWebServer.shutdown()
//    }
//
//    @Test
//    fun `getBuff should return BuffResponse`() {
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("buffResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = buffService.getBuff(0).data!!
//
//            result.apply {
//                Assert.assertTrue(
//                    id == 0 &&
//                            clientId == 1L &&
//                            streamId == 2L &&
//                            duration == 10 &&
//                            priority == 3 &&
//                            participationPoints == 100L &&
//                            expireAt == 10L &&
//                            public == true &&
//                            replay == false &&
//                            status == 3 &&
//                            statusText == "published" &&
//                            name == "BuffName" &&
//                            expiresAt != null &&
//                            (author?.firstName == "testFirstName" && author.lastName == "testLastName") &&
//                            (question == "testQuestion") &&
//                            (answers?.size == 2 && answers[0].title == "testTitle1" && answers[0].id == 1 && answers[0].buffId == 0 && answers[0].bgColor == "000000" && answers[0].fgColor == "FFFFFF")
//                )
//            }
//        }
//    }
//
//    @Test
//    fun `getVodBuffs should return list of BuffVodResponse`() {
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("buffVodResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = buffService.getVodBuffs(0, 0)
//
//            Assert.assertTrue(
//                result.data?.size == 2 &&
//                        result.data[0].id == 0 &&
//                        result.data[0].playAt == 10L &&
//                        result.data[0].resolveAt == 11L &&
//                        result.data[0].expireAt == 12L &&
//                        result.data[0].type == 1 &&
//                        result.data[0].participationPoints == 33L &&
//                        result.metadata?.next == "next" &&
//                        result.metadata.previous == "previous"
//            )
//        }
//    }
// }
