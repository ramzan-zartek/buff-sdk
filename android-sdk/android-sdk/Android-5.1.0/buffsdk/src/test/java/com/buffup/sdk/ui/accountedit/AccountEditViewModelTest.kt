// package com.buffup.sdk.ui.accountedit
//
// import android.app.Application
// import android.net.Uri
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import com.buffup.sdk.data.repositories.account.AccountRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.CompletableDataResult
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.ViewResult
// import com.buffup.sdk.models.account.Account
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.*
// import kotlinx.coroutines.Dispatchers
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
// import java.io.File
//
// @RunWith(MockitoJUnitRunner::class)
// internal class AccountEditViewModelTest : KoinTest {
//
//    private val mockAccountRepository = mock<AccountRepository>()
//    private val mockApplication = mock<Application>()
//    private val mockFileFactory = mock<FileFactory>()
//    private lateinit var accountEditViewModel: AccountEditViewModel
//    private val accountResultObserver: Observer<ViewResult<Account>> = mock()
//    private val hideViewObserver: Observer<Unit> = mock()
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
//        accountEditViewModel = AccountEditViewModel(
//            workDispatcher = Dispatchers.Main,
//            accountRepository = mockAccountRepository,
//            application = mockApplication,
//            fileFactory = mockFileFactory
//        )
//
//        accountEditViewModel.accountViewResult.observeForever(accountResultObserver)
//        accountEditViewModel.hideView.observeForever(hideViewObserver)
//    }
//
//    @After
//    fun after() {
//        accountEditViewModel.accountViewResult.removeObserver(accountResultObserver)
//        accountEditViewModel.hideView.removeObserver(hideViewObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `accountResultObserver should emit account, when account repository return data success`() {
//        runBlocking {
//            val account = generateAccount()
//
//            `when`(mockAccountRepository.getAccount(any())).thenReturn(DataResult.Success(account))
//
//            accountEditViewModel.getAccount(any())
//
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(accountResultObserver, times(1)).onChanged(capture())
//                assertEquals(
//                    ViewResult.Content(account).content,
//                    (firstValue as ViewResult.Content<Account>).content
//                )
//            }
//        }
//    }
//
//    @Test
//    fun `accountResultObserver should emit error, when account repository return data failure`() {
//        runBlocking {
//            val throwable = Throwable("Fail")
//
//            `when`(mockAccountRepository.getAccount(any())).thenReturn(DataResult.Failure(throwable))
//
//            accountEditViewModel.getAccount(any())
//
//            argumentCaptor<ViewResult<Account>>().run {
//                verify(accountResultObserver, times(1)).onChanged(capture())
//                assertEquals(throwable.message, (firstValue as ViewResult.Error).error)
//            }
//            verify(mockAccountRepository, times(1)).getAccount(any())
//        }
//    }
//
//    @Test
//    fun `hideViewObserver should emit value, when all update function succeed`() {
//        runBlocking {
//            val username = "testUsername"
//            val testUri = mock<Uri>()
//
//            `when`(mockAccountRepository.updateUsername(any())).thenReturn(
//                CompletableDataResult.Success
//            )
//            `when`(mockAccountRepository.updateAvatar(any())).thenReturn(CompletableDataResult.Success)
//            `when`(mockFileFactory.createFile(mockApplication, testUri)).thenReturn(File("test"))
//
//            accountEditViewModel.setAvatarUri(testUri)
//            accountEditViewModel.setUsername(username)
//            accountEditViewModel.updateAccount()
//
//            argumentCaptor<Unit>().run {
//                verify(hideViewObserver, times(1)).onChanged(capture())
//                assertEquals(Unit, firstValue)
//            }
//            verify(mockAccountRepository, times(1)).updateAvatar(any())
//            verify(mockAccountRepository, times(1)).updateUsername(any())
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
