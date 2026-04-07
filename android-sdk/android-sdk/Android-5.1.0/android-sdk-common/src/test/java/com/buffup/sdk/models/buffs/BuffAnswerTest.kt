// package com.buffup.sdk.models.buffs
//
// import com.buffup.sdk.data.api.models.buff.BuffAnswerStatsResponse
// import com.buffup.sdk.data.api.models.buff.toBuffAnswer
// import org.junit.Assert.assertEquals
// import org.junit.Assert.assertTrue
// import org.junit.Test
//
// internal class BuffAnswerTest {
//
//    @Test
//    fun `BuffAnswerStatsResponse to Domain Model should return BuffAnswer`() {
//        val buffAnswerStatsResponse = BuffAnswerStatsResponse(
//            id = 0,
//            title = "testTitle",
//            backgroundColor = "#00010",
//            foregroundColor = "#FFFFF",
//            correct = true,
//            percentage = 30.0,
//            totalCount = 10,
//            image = listOf("1", "2", "3", "original"),
//            points = 10
//        )
//
//        val buffAnswer = buffAnswerStatsResponse.toBuffAnswer(BuffStatus.ANSWER_REPORT)
//        (buffAnswer as BuffAnswer.Resolved).let {
//            assertEquals(buffAnswerStatsResponse.id, buffAnswer.id)
//            assertEquals(buffAnswerStatsResponse.title, buffAnswer.title)
//            assertTrue(buffAnswer.image != null)
//            assertEquals(buffAnswerStatsResponse.correct, buffAnswer.correct)
//            assertEquals(buffAnswerStatsResponse.percentage?.toInt(), buffAnswer.percentage)
//            assertEquals(buffAnswerStatsResponse.totalCount, buffAnswer.total)
//        }
//    }
// }
