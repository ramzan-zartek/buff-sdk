// package com.buffup.sdk.services
//
// import com.buffup.sdk.data.api.services.LeaderBoardService
// import com.buffup.util.CoroutineTestRule
// import com.buffup.util.FileUtils
// import kotlinx.coroutines.runBlocking
// import okhttp3.OkHttpClient
// import okhttp3.mockwebserver.MockResponse
// import okhttp3.mockwebserver.MockWebServer
// import org.junit.*
// import retrofit2.Retrofit
// import retrofit2.converter.gson.GsonConverterFactory
// import java.net.HttpURLConnection
//
// internal class LeaderBoardServiceTest {
//    private var mockWebServer = MockWebServer()
//    private lateinit var leaderBoardService: LeaderBoardService
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun setup() {
//        mockWebServer.start()
//
//        leaderBoardService = Retrofit.Builder()
//            .baseUrl(mockWebServer.url("/"))
//            .addConverterFactory(GsonConverterFactory.create())
//            .client(OkHttpClient())
//            .build()
//            .create(LeaderBoardService::class.java)
//    }
//
//    @After
//    fun teardown() {
//        mockWebServer.shutdown()
//    }
//
//    @Test
//    fun `getGlobalLeaderBoard should return LeaderBoardResponse`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("leaderBoardResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = leaderBoardService.getGlobalLeaderBoard()
//
//            Assert.assertTrue(
//                result.data?.ranking?.size == 3
//            )
//            val firstRank = result.data?.ranking?.get(0)
//
//            Assert.assertTrue(
//                firstRank?.firstName == "testFirstName1" &&
//                        firstRank.lastName == "testLastName1" &&
//                        firstRank.id == 1 &&
//                        firstRank.username == "testUsername1" &&
//                        firstRank.locale == "en"
//            )
//        }
//    }
// }
