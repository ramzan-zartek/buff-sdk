// package com.buffup.sdk.models.buffs
//
// import com.buffup.sdk.data.api.models.buff.*
// import org.joda.time.DateTime
// import org.junit.Assert.assertEquals
// import org.junit.Assert.assertTrue
// import org.junit.Test
//
// internal class BuffTest {
//
//    @Test
//    fun `BuffResponse to Domain Model should return Buff`() {
//
//        val createTime = DateTime()
//        val expireTime = DateTime().plusHours(2)
//
//        val imageResponse = listOf("1", "2", "3", "original")
//
//        val buffAnswerResponse = BuffAnswerResponse(
//            id = 0,
//            buffId = 1,
//            title = "testTitle",
//            bgColor = "00010",
//            fgColor = "FFFFF",
//            image = mutableMapOf<Int, BuffImageResponse>().apply {
//                put(0, BuffImageResponse("id0", "key0", "url0"))
//                put(1, BuffImageResponse("id1", "key1", "url1"))
//                put(2, BuffImageResponse("id2", "key2", "url2"))
//            }
//        )
//
//        val buffResponse = BuffResponse(
//            id = 0,
//            clientId = 132,
//            streamId = 22124,
//            duration = 30,
//            priority = 1,
//            playAt = createTime,
//            author = BuffAuthorResponse(0, "firstName", "lastName", imageResponse),
//            language = "en",
//            question = "question",
//            answers = listOf(buffAnswerResponse),
//            delay = 0,
//            expireAt = 0L,
//            expiresAt = expireTime,
//            name = "",
//            participationPoints = 0,
//            public = true,
//            publishedAt = DateTime(),
//            replay = false,
//            resolvedAt = createTime,
//            userId = 0,
//            statusText = "",
//            status = 4,
//            resolveAt = 0,
//            type = 2
//        )
//
//        val buff = buffResponse.toDomainModel()
//
//        assertEquals(buffResponse.id, buff?.id)
//        assertEquals(BuffStatus.QUESTION, buff?.status)
//        assertEquals(buffResponse.priority, buff?.priority)
//        assertEquals(
//            "${buffResponse.author?.firstName} ${buffResponse.author?.lastName}",
//            buff?.author
//        )
//        assertEquals(buffResponse.duration, buff?.visibleTime)
//        assertEquals(buffResponse.question, buff?.question)
//        assertEquals(expireTime, buff?.expiresAt)
//        assertTrue(buff?.image != null)
//        assertEquals(buffAnswerResponse.toDomainModel(), buff?.answers?.get(0))
//    }
// }
