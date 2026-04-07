// package com.buffup.sdk.repository.leaderboard
//
// import com.buffup.sdk.data.api.models.MetadataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardDataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardRankUserResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardResponse
// import com.buffup.sdk.data.api.services.LeaderBoardService
// import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepository
// import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.whenever
// import junit.framework.Assert.assertEquals
// import kotlinx.coroutines.ExperimentalCoroutinesApi
// import kotlinx.coroutines.runBlocking
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.mockito.junit.MockitoJUnitRunner
//
// @OptIn(ExperimentalCoroutinesApi::class)
// @RunWith(MockitoJUnitRunner::class)
// internal class LeaderBoardRepositoryTests : BaseRepositoryTests() {
//
//    private val leaderBoardService = mock<LeaderBoardService>()
//
//    private lateinit var leaderBoardRepository: LeaderBoardRepository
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
//        leaderBoardRepository = LeaderBoardRepositoryImpl(
//            leaderBoardService = leaderBoardService,
//            streamId = 0
//        )
//    }
//
//    @Test
//    fun `should return error on fail fetch stream leader board`() {
//        runBlocking {
//            whenever(leaderBoardService.getStreamLeaderBoard(any(), any(), any()))
//                .thenThrow(getUnknownError())
//
//            val result = leaderBoardRepository.getLeaderBoardsStandings()
//
//            assert(result is DataResult.Failure)
//        }
//    }
//
//    @Test
//    fun `should return error on fail fetch global leader board`() {
//        runBlocking {
//            whenever(leaderBoardService.getStreamLeaderBoard(any(), any(), any()))
//                .thenReturn(getEmptyResponse())
//            whenever(leaderBoardService.getGlobalLeaderBoard(any(), any()))
//                .thenThrow(getUnknownError())
//
//            val result = leaderBoardRepository.getLeaderBoardsStandings()
//
//            assert(result is DataResult.Failure)
//        }
//    }
//
//    @Test
//    fun `should return leader boards ranks`() {
//        runBlocking {
//            whenever(leaderBoardService.getStreamLeaderBoard(any(), any(), any()))
//                .thenReturn(getEmptyResponse())
//            whenever(leaderBoardService.getGlobalLeaderBoard(any(), any()))
//                .thenReturn(getTestResponse())
//
//            val result = leaderBoardRepository.getLeaderBoardsStandings()
//
//            assert(result is DataResult.Success)
//
//            (result as DataResult.Success).let {
//                assertEquals(it.data.first.size, 1)
//                assertEquals(it.data.second.size, 5)
//                assertEquals(it.data.second[0].id, 2)
//                assertEquals(it.data.second[1].id, 0)
//                assertEquals(it.data.second[2].id, 1)
//                assertEquals(it.data.second[3].id, 3)
//                assertEquals(it.data.second[4].id, 4)
//            }
//        }
//    }
//
//    private fun getEmptyResponse() = LeaderBoardResponse(
//        LeaderBoardDataResponse(
//            emptyList(),
//            LeaderBoardRankUserResponse(0, 0, 0, "", "", "", "", "")
//        ),
//        MetadataResponse(null, null)
//    )
//
//    private fun getTestResponse() = LeaderBoardResponse(
//        LeaderBoardDataResponse(
//            mutableListOf<LeaderBoardRankUserResponse>().apply {
//                add(LeaderBoardRankUserResponse(1, 8, 3, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(0, 10, 2, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(2, 14, 1, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(3, 7, 4, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(4, 6, 5, "", "", "", "", ""))
//            },
//            LeaderBoardRankUserResponse(0, 10, 2, "", "", "", "", "")
//        ),
//        MetadataResponse(null, null)
//    )
// }
