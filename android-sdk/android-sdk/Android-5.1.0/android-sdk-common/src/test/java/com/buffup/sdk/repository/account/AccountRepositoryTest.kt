// package com.buffup.sdk.repository.account
//
// import com.buffup.sdk.BaseTest
// import com.buffup.sdk.data.api.models.DataResponse
// import com.buffup.sdk.data.api.models.account.AccountResponse
// import com.buffup.sdk.data.api.services.AccountService
// import com.buffup.sdk.data.repositories.account.AccountRepository
// import com.buffup.sdk.data.repositories.account.AccountRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.account.Account
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.nhaarman.mockitokotlin2.mock
// import kotlinx.coroutines.runBlocking
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.test.inject
// import org.mockito.Mockito.`when`
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class AccountRepositoryTest : BaseTest {
//    private val mockAccountService = mock<AccountService>()
//    private val gson: Gson by inject()
//    private lateinit var accountRepository: AccountRepository
//    private val streamId = 9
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
//        accountRepository = AccountRepositoryImpl(
//            accountService = mockAccountService,
//            gson = gson,
//            streamId = streamId
//        )
//    }
//
//    @Test
//    fun `getAccount with cached object should return cached object`() {
//        runBlocking {
//            val startPoints = 99L
//            val accountResponse = generateAccountResponse(startPoints)
//
//            `when`(mockAccountService.getAccount()).thenReturn(accountResponse)
//
//            val cachedAccount = (accountRepository.getAccount(true) as DataResult.Success).data
//            val outputAccount = (accountRepository.getAccount(false) as DataResult.Success).data
//
//            assert(cachedAccount === outputAccount)
//        }
//    }
//
//    @Test
//    fun `getAccount with null cached object should return new one`() {
//        runBlocking {
//            val startPoints = 99L
//            val accountResponse = generateAccountResponse(startPoints)
//
//            `when`(mockAccountService.getAccount()).thenReturn(accountResponse)
//
//            val outputDataResult = accountRepository.getAccount(false)
//
//            assert(outputDataResult is DataResult.Success<Account>)
//        }
//    }
//
//    private fun generateAccountResponse(startPoints: Long) = DataResponse(
//        AccountResponse(
//            points = startPoints,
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
//            favoriteTeam = "",
//            favoriteSport = ""
//        )
//    )
// }
