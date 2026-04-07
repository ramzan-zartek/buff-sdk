// package com.buffup.sdk.ui.state
//
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import com.buffup.sdk.common.StateDataType
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.leaderboard.LeaderBoardUser
// import com.buffup.sdk.models.state.ProfileSummary
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.*
// import kotlinx.coroutines.runBlocking
// import org.junit.After
// import org.junit.Assert.assertEquals
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.core.context.stopKoin
// import org.mockito.Mockito
// import org.mockito.junit.MockitoJUnitRunner
// import org.koin.test.KoinTest
//
// @RunWith(MockitoJUnitRunner::class)
// internal class StateViewModelTest : KoinTest {
//
//    private val mockStateRepository = mock<StateRepository>()
//    private val viewResultObserver: Observer<StateDataType> = mock()
//    private lateinit var stateViewModel: StateViewModel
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
//        stateViewModel = StateViewModel(
//            stateRepository = mockStateRepository
//        )
//
//        stateViewModel.stateViewData.observeForever(viewResultObserver)
//    }
//
//    @After
//    fun after() {
//        stateViewModel.stateViewData.removeObserver(viewResultObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `init should call all necessary functions`() {
//        runBlocking {
//            verify(mockStateRepository, times(1)).setDataListener(any())
//        }
//    }
//
//    @Test
//    fun `hold data in queue should call repository to hold data in queue`() {
//        runBlocking {
//            stateViewModel.holdDataInQueue()
//            verify(mockStateRepository, times(1)).holdDataInQueue()
//        }
//    }
//
//    @Test
//    fun `when getQueuedData is called and data available, stateViewData should return StateDataType`() {
//        runBlocking {
//            val stateData = generateStateData()
//
//            Mockito.`when`(mockStateRepository.getQueuedData())
//                .thenReturn(DataResult.Success(stateData))
//
//            stateViewModel.getQueuedData()
//
//            argumentCaptor<StateDataType>().run {
//                verify(viewResultObserver, times(1)).onChanged(capture())
//                assertEquals(stateData, firstValue)
//            }
//        }
//    }
//
//    @Test
//    fun `when getQueuedData is called and there is no queued data stateViewData should not be called`() {
//        runBlocking {
//            Mockito.`when`(mockStateRepository.getQueuedData())
//                .thenReturn(null)
//
//            stateViewModel.getQueuedData()
//
//            argumentCaptor<StateDataType>().run {
//                verify(viewResultObserver, times(0)).onChanged(capture())
//            }
//        }
//    }
//
//    private fun generateStateData() = StateDataType(
//        first = ProfileSummary(
//            userName = "testUsername",
//            avatarUrl = "testAvatarUrl",
//            points = 20,
//            rank = 1,
//            totalBuffs = 20,
//            buffsPlayed = 10,
//            buffsResolvable = 30,
//            buffsCorrect = 40,
//            firstName = "",
//            lastName = "",
//            favoriteTeam = "",
//            favoriteSport = ""
//        ),
//        second = listOf(
//            LeaderBoardUser(
//                id = 0,
//                points = 12,
//                rank = 1,
//                currentUser = false,
//                avatarUrl = "testUrl0",
//                userName = "userName0"
//            ),
//            LeaderBoardUser(
//                id = 1,
//                points = 12,
//                rank = 2,
//                currentUser = false,
//                avatarUrl = "testUrl1",
//                userName = "userName1"
//            )
//        )
//    )
// }
