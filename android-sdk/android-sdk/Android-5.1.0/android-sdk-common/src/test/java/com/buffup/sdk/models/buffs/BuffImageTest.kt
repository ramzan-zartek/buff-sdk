// package com.buffup.sdk.models.buffs
//
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class BuffImageTest {
//
//    @Test
//    fun `should return BuffImage`() {
//
//        val buffImageResponse = mutableMapOf<Int, BuffImageResponse>().apply {
//            put(0, BuffImageResponse("id0", "key0", "url0"))
//            put(1, BuffImageResponse("id1", "key1", "url1"))
//            put(2, BuffImageResponse("id2", "key2", "url2"))
//        }
//
//        val buffImage = buffImageResponse.toDomainModel()
//
//        assertEquals(buffImageResponse[0]?.url, buffImage?.urlMdpi)
//        assertEquals(buffImageResponse[1]?.url, buffImage?.urlXhdpi)
//        assertEquals(buffImageResponse[2]?.url, buffImage?.urlXxhdpi)
//    }
//
//    @Test
//    fun `if map size is less than 3 then should return null`() {
//
//        val buffImageResponse = mutableMapOf<Int, BuffImageResponse>().apply {
//            put(0, BuffImageResponse("id0", "key0", "url0"))
//            put(1, BuffImageResponse("id1", "key1", "url1"))
//        }
//
//        val buffImage = buffImageResponse.toDomainModel()
//
//        assert(buffImage == null)
//    }
// }
