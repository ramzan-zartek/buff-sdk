// package com.buffup.sdk.repository.buffs
//
// import com.buffup.sdk.data.repositories.buffs.BuffVodEmitter
// import com.buffup.sdk.models.buffs.BuffStatus
// import com.buffup.sdk.models.buffs.BuffType
// import com.buffup.sdk.models.buffs.BuffVod
// import com.nhaarman.mockitokotlin2.*
// import org.junit.Assert.*
// import org.junit.Before
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.mockito.junit.MockitoJUnitRunner
// import java.util.concurrent.TimeUnit
//
// @RunWith(MockitoJUnitRunner::class)
// class BuffVodEmitterTest {
//
//    private lateinit var buffVodEmitter: BuffVodEmitter
//
//    @Before
//    fun setup() {
//        buffVodEmitter = BuffVodEmitter()
//    }
//
//    @Test
//    fun `answerReportExist should return false if there is no answer report vod buff in the queue`() {
//
//        val buffId = 1213
//        val buffVodList = listOf(
//            BuffVod(
//                id = buffId,
//                time = 2,
//                status = BuffStatus.QUESTION,
//                type = BuffType.PREDICTION,
//                language = "en"
//            )
//        )
//
//        buffVodEmitter.addData(buffVodList, votablesMap)
//
//        assertFalse(buffVodEmitter.answerReportExist(buffId))
//    }
//
//    @Test
//    fun `answerReportExist should return true if answer report vod buff is in the queue`() {
//
//        val buffId = 1213
//        val buffVodList = listOf(
//            BuffVod(
//                id = buffId,
//                time = 2,
//                status = BuffStatus.ANSWER_REPORT,
//                type = BuffType.PREDICTION,
//                language = "en"
//            )
//        )
//
//        buffVodEmitter.addData(buffVodList, votablesMap)
//
//        assertTrue(buffVodEmitter.answerReportExist(buffId))
//    }
//
//    @Test
//    fun `vodBuff should be emitted`() {
//
//        val buffTime = 234L
//        val buffVod = BuffVod(
//            id = 13,
//            time = buffTime,
//            status = BuffStatus.ANSWER_REPORT,
//            type = BuffType.PREDICTION,
//            language = "en"
//        )
//
//        val buffVodListener: ((buffVod: BuffVod) -> Unit) = mock()
//
//        buffVodEmitter.addData(listOf(buffVod), votablesMap)
//
//        buffVodEmitter.setVodBuffListener(buffVodListener)
//
//        buffVodEmitter.setVideoProgress(TimeUnit.SECONDS.toMillis(buffTime))
//
//        argumentCaptor<BuffVod>().run {
//            verify(buffVodListener, times(1)).invoke(capture())
//            assertEquals(buffVod, firstValue)
//        }
//    }
//
//    @Test
//    fun `vodBuff should not be emitted`() {
//
//        val buffTime = 234L
//        val buffVod = BuffVod(
//            id = 13,
//            time = buffTime,
//            type = BuffType.PREDICTION,
//            status = BuffStatus.ANSWER_REPORT,
//            language = "en"
//        )
//
//        val buffVodListener: ((buffVod: BuffVod) -> Unit) = mock()
//
//        buffVodEmitter.addData(listOf(buffVod), votablesMap)
//
//        buffVodEmitter.setVodBuffListener(buffVodListener)
//
//        buffVodEmitter.setVideoProgress(TimeUnit.SECONDS.toMillis(buffTime + 6))
//
//        verify(buffVodListener, times(0)).invoke(any())
//    }
// }
