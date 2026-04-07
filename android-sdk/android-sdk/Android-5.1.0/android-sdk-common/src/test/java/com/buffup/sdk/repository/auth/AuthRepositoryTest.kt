// package com.buffup.sdk.repository.auth
//
// import com.buffup.sdk.common.Constants
// import com.buffup.sdk.common.TokenDecoder
// import com.buffup.sdk.data.api.models.ApiError
// import com.buffup.sdk.data.api.models.auth.SignInResponse
// import com.buffup.sdk.data.api.models.auth.SignInUniqueRequest
// import com.buffup.sdk.data.api.services.AuthService
// import com.buffup.sdk.data.repositories.auth.AuthRepository
// import com.buffup.sdk.data.repositories.auth.AuthRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.BuffError
// import com.buffup.sdk.models.CompletableDataResult
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.google.gson.JsonObject
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.whenever
// import junit.framework.Assert.assertEquals
// import kotlinx.coroutines.ExperimentalCoroutinesApi
// import kotlinx.coroutines.runBlocking
// import okhttp3.MediaType.Companion.toMediaType
// import okhttp3.ResponseBody.Companion.toResponseBody
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.test.inject
// import org.mockito.junit.MockitoJUnitRunner
// import retrofit2.HttpException
// import retrofit2.Response
// import java.util.concurrent.TimeUnit
//
// @RunWith(MockitoJUnitRunner::class)
// internal class AuthRepositoryTest : BaseRepositoryTests() {
//
//    private val gson: Gson by inject()
//    private val mockAuthService = mock<AuthService>()
//    private val mockTokenDecoder = mock<TokenDecoder>()
//
//    private lateinit var authRepository: AuthRepository
//
//    @OptIn(ExperimentalCoroutinesApi::class)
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
//        authRepository = AuthRepositoryImpl(
//            mockAuthService,
//            gson,
//            analytics = mock(),
//            tokenDecoder = mockTokenDecoder
//        )
//    }
//
//    @Test
//    fun `sign in with token and return from preferences stored sdk token and id`() {
//        runBlocking {
//            val token = "token123"
//            val id = 123L
//
//            whenever(mockAuthService.signInWithTokenSDK(any()))
//                .thenReturn(SignInResponse(token, id))
//
//            val result = authRepository.signInSdk()
//
//            assert(result is CompletableDataResult.Success)
//            assertEquals(token, authRepository.getSdkToken())
//            assertEquals(id, authRepository.getSdkId())
//        }
//    }
//
//    @Test
//    fun `sign in with unique and return from preferences stored user token and id`() {
//        runBlocking {
//            val token = ""
//            val id = 123L
//            val uuid = "unique"
//            val locale = "pl"
//
//            whenever(mockAuthService.signInWithUnique(any()))
//                .then {
//                    return@then (it.arguments[0] as? SignInUniqueRequest)?.let {
//                        assertEquals(uuid, it.uuid)
//                        assertEquals(locale, it.locale)
//                        SignInResponse(token, id)
//                    } ?: Throwable()
//                }
//
//            whenever(mockTokenDecoder.getExpirationTime(any())).thenReturn(
//                System.currentTimeMillis() + TimeUnit.HOURS.toMillis(
//                    2
//                )
//            )
//
//            val result = authRepository.signInUnique(
//                unique = uuid,
//                locale = locale,
//                username = "",
//                email = ""
//            )
//
//            assert(result is CompletableDataResult.Success)
//            assertEquals(token, authRepository.getUserToken())
//            assertEquals(id, authRepository.getUserId())
//        }
//    }
//
//    @Test
//    fun `all network functions should return BuffError`() {
//        runBlocking {
//            val code = 1
//            val errorBody = gson.toJson(ApiError("", "", emptyList(), code, ""))
//
//            whenever(mockAuthService.signInWithTokenSDK(any())).thenThrow(getApiError(errorBody))
//            whenever(mockAuthService.signInWithUnique(any())).thenThrow(getApiError(errorBody))
//
//            val signInWithTokenSdkResult = authRepository.signInSdk()
//            val signInWithUniqueResult = authRepository.signInUnique("", "", "", "")
//
//            assert((signInWithTokenSdkResult as? CompletableDataResult.Failure)?.error is BuffError)
//            assert((signInWithUniqueResult as? CompletableDataResult.Failure)?.error is BuffError)
//        }
//    }
//
//    @Test
//    fun `all network functions should return unknown error as throwable`() {
//        runBlocking {
//            whenever(mockAuthService.signInWithTokenSDK(any())).thenThrow(getUnknownError())
//            whenever(mockAuthService.signInWithUnique(any())).thenThrow(getUnknownError())
//
//            val signInWithTokenSdkResult = authRepository.signInSdk()
//            val signInWithUniqueResult = authRepository.signInUnique("", "", "", "")
//
//            assert((signInWithTokenSdkResult as? CompletableDataResult.Failure)?.error is Throwable)
//            assert((signInWithUniqueResult as? CompletableDataResult.Failure)?.error is Throwable)
//        }
//    }
//
//    private fun getApiError(body: String) = HttpException(
//        Response.error<JsonObject>(
//            500,
//            body.toResponseBody(Constants.Network.APPLICATION_JSON.toMediaType())
//        )
//    )
// }
