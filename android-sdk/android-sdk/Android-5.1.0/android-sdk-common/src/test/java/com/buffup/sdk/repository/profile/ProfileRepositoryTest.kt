// package com.buffup.sdk.repository.profile
//
// import com.buffup.sdk.data.api.models.DataResponse
// import com.buffup.sdk.data.api.models.account.AccountResponse
// import com.buffup.sdk.data.api.models.account.toDomainModel
// import com.buffup.sdk.data.api.services.ProfileService
// import com.buffup.sdk.data.repositories.profile.ProfileRepository
// import com.buffup.sdk.data.repositories.profile.ProfileRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.whenever
// import kotlinx.coroutines.runBlocking
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.test.inject
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class ProfileRepositoryTest : BaseRepositoryTests() {
//
//    private val profileService = mock<ProfileService>()
//    private val gson: Gson by inject()
//    private lateinit var profileRepository: ProfileRepository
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
//        profileRepository = ProfileRepositoryImpl(
//            profileService,
//            gson
//        )
//    }
//
//    @Test
//    fun `should return error on fail fetch profile`() {
//        runBlocking {
//            whenever(profileService.getProfile(any()))
//                .thenThrow(getUnknownError())
//
//            val result = profileRepository.getProfile(0)
//
//            assert(result is DataResult.Failure)
//        }
//    }
//
//    @Test
//    fun `should return account`() {
//        runBlocking {
//            val response = getAccountResponse()
//
//            whenever(profileService.getProfile(any()))
//                .thenReturn(response)
//
//            val result = profileRepository.getProfile(0)
//
//            assert((result as DataResult.Success).data == response.data.toDomainModel())
//        }
//    }
//
//    private fun getAccountResponse() = DataResponse(
//        AccountResponse(
//            points = 0,
//            userName = "",
//            firstName = "",
//            lastName = "",
//            locale = "",
//            followers = 0,
//            following = 0,
//            followRequests = 0,
//            id = 0,
//            photo = "",
//            public = true,
//            globalRank = 0,
//            rank = 0,
//            email = "",
//            favoriteSport = "",
//            favoriteTeam = ""
//        )
//    )
// }
