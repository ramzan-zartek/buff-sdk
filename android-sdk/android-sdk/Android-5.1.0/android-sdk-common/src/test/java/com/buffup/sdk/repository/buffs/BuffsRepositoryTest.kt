// package com.buffup.sdk.repository.buffs
//
// import com.buffup.sdk.BaseTest
// import com.buffup.sdk.data.PubNubListener
// import com.buffup.sdk.data.api.models.DataResponse
// import com.buffup.sdk.data.api.models.buff.*
// import com.buffup.sdk.data.api.models.pubnub.PubNubMessage
// import com.buffup.sdk.data.api.models.pubnub.PubNubType
// import com.buffup.sdk.data.api.services.AccountService
// import com.buffup.sdk.data.api.services.BuffService
// import com.buffup.sdk.data.repositories.buffs.BuffsRepository
// import com.buffup.sdk.data.repositories.buffs.BuffsRepositoryImpl
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.times
// import com.nhaarman.mockitokotlin2.verify
// import com.pubnub.api.PubNub
// import junit.framework.Assert.assertEquals
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.ExperimentalCoroutinesApi
// import kotlinx.coroutines.runBlocking
// import org.joda.time.DateTime
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.test.inject
// import org.mockito.ArgumentCaptor
// import org.mockito.Mockito.`when`
// import org.mockito.junit.MockitoJUnitRunner
// import java.util.concurrent.TimeUnit
//
// @OptIn(ExperimentalCoroutinesApi::class)
// @RunWith(MockitoJUnitRunner::class)
// internal class BuffsRepositoryTest : BaseTest {
//
//    private val mockPubNub = mock<PubNub>()
//    private val buffService = mock<BuffService>()
//    private val accountService = mock<AccountService>()
//    private val gson: Gson by inject()
//    private val streamId = 9
//    private val languageTag = "en"
//    private lateinit var buffsRepository: BuffsRepository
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
//        buffsRepository = BuffsRepositoryImpl(
//            pubNub = mockPubNub,
//            gson = gson,
//            workDispatcher = Dispatchers.Main,
//            languageTag = languageTag,
//            buffService = buffService,
//            accountService = accountService,
//            streamId = streamId,
//            analytics = mock(),
//            streamDataStore = mock()
//        )
//    }
//
//    @Test
//    fun `init should call all necessary functions`() {
//        runBlocking {
//            buffsRepository.init(false, 0, {})
//            verify(mockPubNub, times(1)).removeListener(any())
//            verify(mockPubNub, times(1)).addListener(any())
//        }
//    }
//
//    @Test
//    fun `sendAnswer should call request to api with vote`() {
//        runBlocking {
//
//            `when`(buffService.answerBuff(any(), any())).thenReturn(BuffAnswerVoteResponse(0, 0, 0))
//
//            val buffId = 10
//            val answerId = 11
//
//            buffsRepository.sendAnswer(buffId, answerId)
//
//            verify(buffService, times(1)).answerBuff(buffId, BuffAnswerVoteRequest(answerId))
//        }
//    }
//
//    @Test
//    fun `when startTimestamp is set and video progress is after buff created time listener should be invoked `() {
//        runBlocking {
//            val nowTime = DateTime.now()
//            val startTimestamp = nowTime.millis
//            val playAt = nowTime.plusSeconds(10)
//            val progressTime = TimeUnit.SECONDS.toMillis(15)
//
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//            val bufPubNub = generateBuffPubNub(type = PubNubType.PUBLISHED, id = 0, playAt = playAt)
//            val mockListener: (() -> Unit) = mock()
//
//            buffsRepository.init(false, startTimestamp) {}
//            buffsRepository.setNewBuffListener(mockListener)
//
//            // capture pub nub listener to manually send messages
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//
//            // get current listener added in init
//            val listener = listenerCaptor.value
//            listener.message(PubNubMessage.Buff(bufPubNub))
//
//            buffsRepository.setVideoProgress(progressTime)
//
//            // check
//            verify(mockListener, times(1)).invoke()
//        }
//    }
//
//    @Test
//    fun `when startTimestamp is set and video progress is before buff created time listener should not be invoked`() {
//        runBlocking {
//            val nowTime = DateTime.now()
//            val startTimestamp = nowTime.millis
//            val playAt = nowTime.plusSeconds(10)
//            val progressTime = TimeUnit.SECONDS.toMillis(5)
//
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//            val bufPubNub = generateBuffPubNub(type = PubNubType.PUBLISHED, id = 0, playAt = playAt)
//            val mockListener: (() -> Unit) = mock()
//
//            buffsRepository.init(false, startTimestamp, {})
//            buffsRepository.setNewBuffListener(mockListener)
//
//            // capture pub nub listener to manually send messages
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//
//            // get current listener added in init
//            val listener = listenerCaptor.value
//            listener.message(PubNubMessage.Buff(bufPubNub))
//
//            buffsRepository.setVideoProgress(progressTime)
//
//            // check
//            verify(mockListener, times(0)).invoke()
//        }
//    }
//
//    @Test
//    fun `getBuff should return all not expired buff in correct order`() {
//        runBlocking {
//            val pubNubMessages = generatePubNubMessages()
//            val listenerCaptor = ArgumentCaptor.forClass(PubNubListener::class.java)
//
//            // mock setup pub nub
//            `when`(buffService.answerBuff(any(), any())).thenReturn(BuffAnswerVoteResponse(0, 0, 0))
//            `when`(buffService.getBuffStats(any())).thenReturn(generateBuffStatsResponse(0, 2))
//            buffsRepository.init(false, null, {})
//
//            // capture pub nub listener to manually send messages
//            verify(mockPubNub, times(1)).addListener(listenerCaptor.capture())
//            // get current listener added in init
//            val listener = listenerCaptor.value
//
//            // send answer to add buffs ids to voted list (it will be important to check if fetch report)
//            buffsRepository.sendAnswer(2, 2)
//            buffsRepository.sendAnswer(7, 7)
//            buffsRepository.sendAnswer(9, 9)
//
//            // call all prepared pub nub messages using captured listener,
//            // buff repository should receive this messages
//            pubNubMessages.forEach { listener.message(PubNubMessage.Buff(it)) }
//
//            // now we will get buffs one at the time, and check order
//            assertEquals(3, buffsRepository.getBuff()!!.id)
//            assertEquals(11, buffsRepository.getBuff()!!.id)
//            assertEquals(2, buffsRepository.getBuff()!!.id)
//            assertEquals(6, buffsRepository.getBuff()!!.id)
//            assertEquals(7, buffsRepository.getBuff()!!.id)
//            assertEquals(9, buffsRepository.getBuff()!!.id)
//            assertEquals(10, buffsRepository.getBuff()!!.id)
//        }
//    }
//
//    private fun generatePubNubMessages(): List<BuffPubNub> {
//        val list = mutableListOf<BuffPubNub>()
//        val playAt = DateTime.now()
//        // 1 should be skipped, type
//        list.add(generateBuffPubNub(PubNubType.QUEUED, 1, playAt))
//        list.add(generateBuffPubNub(PubNubType.RESOLVED, 2))
//        list.add(generateBuffPubNub(PubNubType.PUBLISHED, 3, playAt)) // # 1
//        // 4 should be skipped, expired
//        list.add(generateBuffPubNub(PubNubType.PUBLISHED, 4, playAt, expired = true))
//        // 5 should be skipped, type
//        list.add(generateBuffPubNub(PubNubType.QUEUED, 5, playAt))
//        // 6 shouldn't be skipped, didn't vote
//        list.add(generateBuffPubNub(PubNubType.EXPIRED, 6))
//        list.add(generateBuffPubNub(PubNubType.EXPIRED, 7))
//        // 8 should be skipped, incorrect language
//        list.add(generateBuffPubNub(PubNubType.PUBLISHED, 8, playAt, language = "pl"))
//        list.add(generateBuffPubNub(PubNubType.RESOLVED, 9))
//        // 10 shouldn't be skipped, didn't voted
//        list.add(generateBuffPubNub(PubNubType.RESOLVED, 10))
//        list.add(generateBuffPubNub(PubNubType.PUBLISHED, 11, playAt)) // # 2
//
//        return list
//    }
//
//    private fun generateBuffPubNub(
//        type: PubNubType,
//        id: Int,
//        playAt: DateTime? = null,
//        expired: Boolean = false,
//        language: String? = null
//    ) = BuffPubNub(
//        pubNubType = type,
//        data = BuffPubNubData(
//            id = id,
//            clientId = 0,
//            streamId = 0,
//            language = language ?: "en",
//            publishedAt = playAt,
//            expiresAt =
//            if (expired) DateTime.now().minusMinutes(10)
//            else DateTime.now().plusHours(1),
//            resolvedAt = DateTime.now().minusSeconds(10),
//            author = null,
//            resolveAt = 0,
//            playAt = playAt ?: DateTime.now(),
//            participationPoints = 0,
//            priority = 0,
//            expireAt = 0,
//            type = 2,
//            createdAt = DateTime.now(),
//            updatedAt = null,
//            question = "",
//            duration = 0,
//            deletedAt = null,
//            status = when (type) {
//                PubNubType.EXPIRED -> 3
//                PubNubType.RESOLVED -> 4
//                else -> 2
//            },
//            totalAnswers = 0,
//            answers = null,
//            statusText = "",
//            title = "",
//            text = "",
//            buttonLink = null,
//            buttonText = null,
//            images = null
//        )
//    )
//
//    private fun generateBuffStatsResponse(
//        id: Int = 0,
//        status: Int = 2
//    ) = DataResponse(
//        BuffStatsResponse(
//            answerStats = emptyList(),
//            question = "",
//            type = 0,
//            statusText = "",
//            status = status,
//            participationPoints = 0,
//            totalAnswers = 0,
//            userAnswer = 0,
//            author = BuffAuthorResponse(0, "", "", null),
//            duration = 20,
//            id = id,
//            priority = 1
//        )
//    )
// }
