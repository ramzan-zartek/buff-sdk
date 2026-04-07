// package com.buffup.sdk.services
//
// import com.buffup.sdk.data.api.services.ProfileService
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
// internal class ProfileServiceTest {
//
//    private var mockWebServer = MockWebServer()
//    private lateinit var profileService: ProfileService
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun setup() {
//        mockWebServer.start()
//
//        profileService = Retrofit.Builder()
//            .baseUrl(mockWebServer.url("/"))
//            .addConverterFactory(GsonConverterFactory.create())
//            .client(OkHttpClient())
//            .build()
//            .create(ProfileService::class.java)
//    }
//
//    @After
//    fun teardown() {
//        mockWebServer.shutdown()
//    }
//
//    @Test
//    fun `getProfile should return AccountResponse`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("accountResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = profileService.getProfile(0).data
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
//    fun `getProfileSummary should return ProfileSummaryResponse`() {
//
//        runBlocking {
//            val mockResponse = MockResponse()
//                .setResponseCode(HttpURLConnection.HTTP_OK)
//                .setBody(FileUtils.readTestResourceFile("profileSummaryResponse.json"))
//
//            mockWebServer.enqueue(mockResponse)
//
//            val result = profileService.getProfileSummary(0).data
//            Assert.assertTrue(
//                result.rank == 1L &&
//                        result.points == 10L &&
//                        result.username == "testUsername" &&
//                        result.firstName == "firstName" &&
//                        result.lastName == "lastName" &&
//                        result.favoriteSport == "favoriteSport" &&
//                        result.favoriteTeam == "favoriteTeam" &&
//                        result.photo == "testPhoto" &&
//                        result.totalBuffs == 20L &&
//                        result.buffsPlayed == 30L &&
//                        result.buffsCorrect == 40L &&
//                        result.buffsResolvable == 50L
//            )
//        }
//    }
// }
