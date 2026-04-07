// package com.buffup.sdk.models.buffs
//
// import com.buffup.sdk.data.api.models.buff.BuffVodResponse
// import com.buffup.sdk.data.api.models.buff.toDomainModel
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class BuffVodTest {
//
//    @Test
//    fun `should return list of BuffVod`() {
//
//        val buffVodResponse = BuffVodResponse(
//            id = 0,
//            playAt = 2020,
//            expireAt = 2030,
//            resolveAt = 2040,
//            language = "",
//            type = 1,
//            participationPoints = 0
//        )
//
//        val buffVodList = buffVodResponse.toDomainModel()
//
//        assertEquals(3, buffVodList.size)
//        assertEquals(
//            buffVodResponse.playAt,
//            buffVodList.find { it.status == BuffStatus.QUESTION }?.time
//        )
//        assertEquals(
//            buffVodResponse.expireAt,
//            buffVodList.find { it.status == BuffStatus.EXPIRED_REPORT }?.time
//        )
//        assertEquals(
//            buffVodResponse.resolveAt,
//            buffVodList.find { it.status == BuffStatus.ANSWER_REPORT }?.time
//        )
//    }
//
//    @Test
//    fun `when id is null should return empty list of BuffVod`() {
//
//        val buffVodResponse = BuffVodResponse(
//            id = null,
//            playAt = 2020,
//            expireAt = 2030,
//            resolveAt = 2040,
//            language = "",
//            type = 1,
//            participationPoints = 0
//        )
//        val buffVodList = buffVodResponse.toDomainModel()
//
//        assertEquals(0, buffVodList.size)
//    }
//
//    @Test
//    fun `when resolveAt is null should return list of BuffVod`() {
//
//        val buffVodResponse = BuffVodResponse(
//            id = 0,
//            playAt = 2020,
//            expireAt = null,
//            resolveAt = 2020,
//            language = "",
//            type = 1,
//            participationPoints = 0
//        )
//        val buffVodList = buffVodResponse.toDomainModel()
//
//        assertEquals(2, buffVodList.size)
//    }
//
//    @Test
//    fun `when expireAt is null should return list of BuffVod`() {
//
//        val buffVodResponse = BuffVodResponse(
//            id = 0,
//            playAt = 2020,
//            expireAt = 2030,
//            resolveAt = null,
//            type = 1,
//            participationPoints = 0,
//            language = ""
//        )
//        val buffVodList = buffVodResponse.toDomainModel()
//
//        assertEquals(2, buffVodList.size)
//    }
// }
