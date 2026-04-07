// package com.buffup.sdk.ui.profile
//
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import com.buffup.sdk.data.repositories.profile.ProfileRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.ViewResult
// import com.buffup.sdk.models.account.Account
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.*
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.runBlocking
// import org.junit.*
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.core.context.stopKoin
// import org.koin.test.KoinTest
// import org.mockito.Mockito
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class ProfileDetailsViewModelTest : KoinTest {
//
//    private val mockProfileRepository = mock<ProfileRepository>()
//    private val viewResultObserver: Observer<ViewResult<Account>> = mock()
//    private lateinit var profileDetailsViewModel: ProfileDetailsViewModel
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
//        profileDetailsViewModel = ProfileDetailsViewModel(
//            workDispatcher = Dispatchers.Main,
//            profileRepository = mockProfileRepository
//        )
//
//        profileDetailsViewModel.profileViewResult.observeForever(viewResultObserver)
//    }
//
//    @After
//    fun after() {
//        profileDetailsViewModel.profileViewResult.removeObserver(viewResultObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `profileViewResult should return account, when account repository return data success`() {
//        runBlocking {
//            val account = generateAccount()
//
//            Mockito.`when`(mockProfileRepository.getProfile(any()))
//                .thenReturn(DataResult.Success(account))
//
//            profileDetailsViewModel.getProfile(0)
//
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(viewResultObserver, times(2)).onChanged(capture())
//                Assert.assertEquals(ViewResult.Loading, firstValue)
//                Assert.assertEquals(
//                    ViewResult.Content(account).content,
//                    (secondValue as ViewResult.Content<Account>).content
//                )
//            }
//        }
//    }
//
//    @Test
//    fun `profileViewResult should return error, when account repository return data failure`() {
//        runBlocking {
//            val throwable = Throwable("Fail")
//
//            Mockito.`when`(mockProfileRepository.getProfile(any()))
//                .thenReturn(DataResult.Failure(throwable))
//
//            profileDetailsViewModel.getProfile(0)
//
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(viewResultObserver, times(2)).onChanged(capture())
//                Assert.assertEquals(ViewResult.Loading, firstValue)
//                Assert.assertEquals(throwable.message, (secondValue as ViewResult.Error).error)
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
//        favoriteTeam = "",
//        favoriteSport = ""
//    )
// }
