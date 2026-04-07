// package com.buffup.sdk.repository.state
//
// import com.buffup.sdk.common.StateDataType
// import com.buffup.sdk.data.PubNubListener
// import com.buffup.sdk.data.api.models.DataResponse
// import com.buffup.sdk.data.api.models.MetadataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardDataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardRankUserResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardResponse
// import com.buffup.sdk.data.api.models.pubnub.PubNubMessage
// import com.buffup.sdk.data.api.models.pubnub.PubNubType
// import com.buffup.sdk.data.api.models.state.ProfileSummaryResponse
// import com.buffup.sdk.data.api.models.state.StatePubNub
// import com.buffup.sdk.data.api.models.state.StatePubNubBody
// import com.buffup.sdk.data.api.services.LeaderBoardService
// import com.buffup.sdk.data.api.services.ProfileService
// import com.buffup.sdk.data.repositories.stream.SettingsDataStore
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.nhaarman.mockitokotlin2.*
// import com.pubnub.api.PubNub
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.ExperimentalCoroutinesApi
// import kotlinx.coroutines.runBlocking
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.mockito.ArgumentCaptor
// import org.mockito.Mockito.`when`
// import org.mockito.junit.MockitoJUnitRunner
//
// @OptIn(ExperimentalCoroutinesApi::class)
// @RunWith(MockitoJUnitRunner::class)
// internal class StateRepositoryTests : BaseRepositoryTests() {
//
//    private val mockPubNub = mock<PubNub>()
//    private val mockProfileService = mock<ProfileService>()
//    private val mockStreamDataStore = mock<SettingsDataStore>()
//    private val mockLeaderBoardService = mock<LeaderBoardService>()
//    private lateinit var stateRepository: StateRepository
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun before() {
//        startKoin {
//            modules(listOf(commonModule, networkModule, dataModule, viewModelModule))
//        }
//
//        stateRepository = StateRepositoryImpl(
//            pubNub = mockPubNub,
//            gson = Gson(),
//            workDispatcher = Dispatchers.Main,
//            profileService = mockProfileService,
//            leaderBoardService = mockLeaderBoardService,
//            streamId = 0,
//            streamDataStore = mockStreamDataStore
//        )
//    }
//
//    @Test
//    fun `should return account summary and leader board`() {
//        runBlocking {
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//            val dataListener: (DataResult<StateDataType>) -> Unit = mock()
//
//            `when`(mockProfileService.getProfileSummary(any()))
//                .thenReturn(createProfileSummaryResponse())
//            `when`(mockLeaderBoardService.getStreamLeaderBoard(any(), any(), any()))
//                .thenReturn(createLeaderBoardResponse())
//
//            stateRepository.setDataListener(dataListener)
//
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//            val pubNubListener = listenerCaptor.value
//            pubNubListener.message(createEmptyPubNubState())
//
//            argumentCaptor<DataResult<StateDataType>>().apply {
//                verify(dataListener, times(1)).invoke(capture())
//                assert(firstValue is DataResult.Success)
//            }
//        }
//    }
//
//    @Test
//    fun `should return data result failure on fail fetch summary`() {
//        runBlocking {
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//            val dataListener: (DataResult<StateDataType>) -> Unit = mock()
//
//            `when`(mockProfileService.getProfileSummary(any()))
//                .thenThrow(getUnknownError())
//
//            stateRepository.setDataListener(dataListener)
//
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//            val pubNubListener = listenerCaptor.value
//            pubNubListener.message(createEmptyPubNubState())
//
//            argumentCaptor<DataResult<StateDataType>>().apply {
//                verify(dataListener, times(1)).invoke(capture())
//                assert(firstValue is DataResult.Failure)
//            }
//        }
//    }
//
//    @Test
//    fun `should return data result failure on fail fetch leader board`() {
//        runBlocking {
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//            val dataListener: (DataResult<StateDataType>) -> Unit = mock()
//
//            `when`(mockProfileService.getProfileSummary(any()))
//                .thenReturn(createProfileSummaryResponse())
//            `when`(mockLeaderBoardService.getStreamLeaderBoard(any(), any(), any()))
//                .thenThrow(getUnknownError())
//
//            stateRepository.setDataListener(dataListener)
//
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//            val pubNubListener = listenerCaptor.value
//            pubNubListener.message(createEmptyPubNubState())
//
//            argumentCaptor<DataResult<StateDataType>>().apply {
//                verify(dataListener, times(1)).invoke(capture())
//                assert(firstValue is DataResult.Failure)
//            }
//        }
//    }
//
//    private fun createLeaderBoardResponse() =
//        LeaderBoardResponse(
//            LeaderBoardDataResponse(
//                emptyList(),
//                LeaderBoardRankUserResponse(0, 0, 0, "", "", "", "", "")
//            ),
//            MetadataResponse(null, null)
//        )
//
//    private fun createProfileSummaryResponse() =
//        DataResponse(ProfileSummaryResponse("", null, "", "", "", "", 0, 0, 0, 0, 0, 0))
//
//    private fun createEmptyPubNubState() =
//        PubNubMessage.State(
//            StatePubNub(
//                PubNubType.STATE_CHANGED,
//                StatePubNubBody(0, 0, 0, null, null, null, null)
//            )
//        )
// }
