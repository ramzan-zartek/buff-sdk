// package com.buffup.sdk.ui.leaderboard
//
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import com.buffup.sdk.common.LeaderBoardViewContent
// import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.ViewResult
// import com.buffup.sdk.models.leaderboard.LeaderBoardUser
// import com.buffup.sdk.ui.accountedit.AccountMockRepository
// import com.buffup.sdk.ui.buffs.BuffsMockRepository
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.argumentCaptor
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.times
// import com.nhaarman.mockitokotlin2.verify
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
// import org.mockito.Mockito
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class LeaderBoardViewModelTest : KoinTest {
//
//    private val mockLeaderBoardRepository = mock<LeaderBoardRepository>()
//    private val viewResultObserver: Observer<ViewResult<LeaderBoardViewContent>> = mock()
//    private val pointsResultObserver: Observer<Long> = mock()
//
//    private lateinit var leaderBoardViewModel: LeaderBoardViewModel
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
//        leaderBoardViewModel = LeaderBoardViewModel(
//            workDispatcher = Dispatchers.Main,
//            leaderBoardRepository = mockLeaderBoardRepository,
//            accountRepository = AccountMockRepository.repository,
//            buffsRepository = BuffsMockRepository.repository
//        )
//
//        leaderBoardViewModel.leaderBoard.observeForever(viewResultObserver)
//        leaderBoardViewModel.userPoints.observeForever(pointsResultObserver)
//    }
//
//    @After
//    fun after() {
//        leaderBoardViewModel.leaderBoard.removeObserver(viewResultObserver)
//        leaderBoardViewModel.userPoints.removeObserver(pointsResultObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `leaderBoard should return LeaderBoardViewContent, when repository return data success`() {
//        runBlocking {
//            val leaderBoardViewContent = generateLeaderBoardViewContent()
//
//            Mockito.`when`(mockLeaderBoardRepository.getLeaderBoardsStandings())
//                .thenReturn(DataResult.Success(leaderBoardViewContent))
//
//            leaderBoardViewModel.getLeaderBoard()
//
//            argumentCaptor<ViewResult<LeaderBoardViewContent>>().run {
//                verify(viewResultObserver, times(2)).onChanged(capture())
//                assertEquals(
//                    leaderBoardViewContent,
//                    (secondValue as ViewResult.Content<LeaderBoardViewContent>).content
//                )
//            }
//        }
//    }
//
//    @Test
//    fun `leaderBoard should return error, when repository return data failure`() {
//        runBlocking {
//            val throwable = Throwable("Fail")
//
//            Mockito.`when`(mockLeaderBoardRepository.getLeaderBoardsStandings())
//                .thenReturn(DataResult.Failure(throwable))
//
//            leaderBoardViewModel.getLeaderBoard()
//
//            argumentCaptor<ViewResult<LeaderBoardViewContent>>().run {
//                verify(viewResultObserver, times(2)).onChanged(capture())
//                assertEquals(ViewResult.Loading, firstValue)
//                assertEquals(throwable.message, (secondValue as ViewResult.Error).error)
//            }
//        }
//    }
//
//    private fun generateLeaderBoardViewContent() = LeaderBoardViewContent(
//        first = listOf(
//            LeaderBoardUser(
//                id = 0,
//                points = 12,
//                rank = 1,
//                userName = "testUser",
//                avatarUrl = "testAvatarUrl",
//                currentUser = false
//            )
//        ),
//        second = listOf(
//            LeaderBoardUser(
//                id = 1,
//                points = 12,
//                rank = 1,
//                userName = "testUser1",
//                avatarUrl = "testAvatarUrl1",
//                currentUser = false
//            )
//        )
//    )
// }
