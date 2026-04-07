package com.buffup.sdk.services

import com.buffup.sdk.data.api.services.AuthService
import com.buffup.util.CoroutineTestRule
import com.buffup.util.FileUtils
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.HttpURLConnection

internal class AuthServiceTest {
    private var mockWebServer = MockWebServer()
    private lateinit var authService: AuthService
    private val mockResponse = MockResponse()
        .setResponseCode(HttpURLConnection.HTTP_OK)
        .setBody(FileUtils.readTestResourceFile("signInResponse.json"))

    @get:Rule
    val coroutineTestRule = CoroutineTestRule()

    @Before
    fun setup() {
        mockWebServer.start()

        authService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient())
            .build()
            .create(AuthService::class.java)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `signInWithTokenSDK should return SignInResponse`() {
        runBlocking {
            mockWebServer.enqueue(mockResponse)
        }
    }

    @Test
    fun `signInWithUnique should return SignInResponse`() {
        runBlocking {
            mockWebServer.enqueue(mockResponse)
        }
    }
}
