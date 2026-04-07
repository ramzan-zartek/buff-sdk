// package com.buffup.sdk.ui.points
//
// import android.content.Context
// import android.content.res.Resources
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import app.cash.turbine.test
// import com.buffup.sdk.data.repositories.account.AccountRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.ViewResult
// import com.buffup.sdk.models.account.Account
// import com.buffup.sdk.ui.config.theme.LightTheme
// import com.buffup.sdk.ui.config.theme.ThemeAttributes
// import com.buffup.sdk.ui.config.theme.ThemeProvider
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.*
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.flow.MutableStateFlow
// import kotlinx.coroutines.flow.StateFlow
// import kotlinx.coroutines.runBlocking
// import org.junit.After
// import org.junit.Assert.assertEquals
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.core.context.stopKoin
// import org.koin.test.KoinTest
// import org.mockito.Mockito.`when`
// import org.mockito.junit.MockitoJUnitRunner
// import kotlin.time.ExperimentalTime
//
// @OptIn(ExperimentalTime::class)
// @RunWith(MockitoJUnitRunner::class)
// internal class PointsViewModelTest : KoinTest {
//    private val mockAccountRepository = mock<AccountRepository>()
//    private val viewResultObserver: Observer<ViewResult<Account>> = mock()
//    private lateinit var pointsViewModel: PointsViewModel
//    private val mockContext = mock<Context>()
//    private val mockResources: Resources = mock()
//
//    private val lightTheme: LightTheme by lazy {
//        LightTheme(mockContext)
//    }
//
//    private var mockTheme = object : ThemeProvider {
//        override val themeFlow: StateFlow<ThemeAttributes>
//            get() = MutableStateFlow(lightTheme)
//
//        override suspend fun loadTheme() {
//        }
//    }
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
//        whenever(mockContext.resources).thenReturn(mockResources)
//
//        pointsViewModel = PointsViewModel(
//            workDispatcher = Dispatchers.Main,
//            accountRepository = mockAccountRepository,
//            themeProvider = mockTheme
//        )
//
//        pointsViewModel.accountViewResult.observeForever(viewResultObserver)
//    }
//
//    @After
//    fun after() {
//        pointsViewModel.accountViewResult.removeObserver(viewResultObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `init should call all necessary functions`() {
//        runBlocking {
//            verify(mockAccountRepository, times(1)).getAccount(any())
//        }
//    }
//
//    @Test
//    fun `accountViewResult should return account, when account repository return data success`() {
//        runBlocking {
//            val account = generateAccount()
//
//            `when`(mockAccountRepository.getAccount()).thenReturn(MutableStateFlow(account))
//            pointsViewModel.getAccount(false)
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(viewResultObserver, times(1)).onChanged(capture())
//                assertEquals(ViewResult.Loading, firstValue)
//            }
//            mockAccountRepository.getAccount().test {
//                assertEquals(expectItem(), account)
//            }
//        }
//    }
//
//    @Test
//    fun `accountViewResult should return error, when account repository return data failure`() {
//        runBlocking {
//
//            `when`(mockAccountRepository.getAccount()).thenReturn(MutableStateFlow(null))
//
//            pointsViewModel.getAccount(false)
//
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(viewResultObserver, times(1)).onChanged(capture())
//                assertEquals(ViewResult.Loading, firstValue)
//            }
//
//            mockAccountRepository.getAccount().test {
//                assertEquals(expectItem(), null)
//            }
//        }
//    }
//
//    private fun generateAccount() = Account(
//        points = 0,
//        userName = "",
//        firstName = "",
//        lastName = "",
//        locale = "",
//        followers = 0,
//        following = 0,
//        followRequests = 0,
//        id = 0,
//        photo = "",
//        public = true,
//        globalRank = 0,
//        email = "",
//        favoriteSport = "",
//        favoriteTeam = ""
//    )
// }
