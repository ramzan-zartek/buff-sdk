// package com.buffup.sdk.services
//
// import com.buffup.sdk.common.Constants
// import com.buffup.sdk.data.api.services.AccountService
// import com.buffup.util.CoroutineTestRule
// import com.buffup.util.FileUtils
// import kotlinx.coroutines.runBlocking
// import okhttp3.MediaType.Companion.toMediaType
// import okhttp3.MultipartBody
// import okhttp3.OkHttpClient
// import okhttp3.RequestBody.Companion.toRequestBody
// import okhttp3.mockwebserver.MockResponse
// import okhttp3.mockwebserver.MockWebServer
// import org.junit.*
// import retrofit2.Retrofit
// import retrofit2.converter.gson.GsonConverterFactory
// import java.net.HttpURLConnection
//
// internal class AccountServiceTest {
//    private var mockWebServer = MockWebServer()
//    private lateinit var accountService: AccountService
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun setup() {
//        mockWebServer.start()
//
//        accountService = Retrofit.Builder()
//            .baseUrl(mockWebServer.url("/"))
//            .addConverterFactory(GsonConverterFactory.create())
//            .client(OkHttpClient())
//            .build()
//            .create(AccountService::class.java)
//    }
//
//    @After
//    fun teardown() {
//        mockWebServer.shutdown()
//    }
//
//    @Test
//    fun `get account should return AccountResponse`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("accountResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = accountService.getAccount().data
//            Assert.assertTrue(
//                result.id == 0L &&
//                        result.firstName == "testFirstName" &&
//                        result.lastName == "testLastName" &&
//                        result.userName == "testUsername" &&
//                        result.photo == "testPhoto" &&
//                        result.globalRank == 10L &&
//                        result.points == 9L &&
//                        result.locale == "en" &&
//                        result.public == true &&
//                        result.following == 8L &&
//                        result.followers == 7L &&
//                        result.followRequests == 6L &&
//                        result.email == "testEmail" &&
//                        result.favoriteSport == "testSport" &&
//                        result.favoriteTeam == "testTeam"
//            )
//        }
//    }
//
//    @Test
//    fun `update account photo should return AccountResponse`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("accountResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = accountService.updatePhoto(
//                MultipartBody.Part.createFormData(
//                    "", "", "".toRequestBody(Constants.Network.APPLICATION_JSON.toMediaType())
//                )
//            ).data
//            Assert.assertTrue(
//                result.id == 0L &&
//                        result.firstName == "testFirstName" &&
//                        result.lastName == "testLastName" &&
//                        result.userName == "testUsername" &&
//                        result.photo == "testPhoto" &&
//                        result.globalRank == 10L &&
//                        result.points == 9L &&
//                        result.locale == "en" &&
//                        result.public == true &&
//                        result.following == 8L &&
//                        result.followers == 7L &&
//                        result.followRequests == 6L &&
//                        result.email == "testEmail" &&
//                        result.favoriteSport == "testSport" &&
//                        result.favoriteTeam == "testTeam"
//            )
//        }
//    }
// }
