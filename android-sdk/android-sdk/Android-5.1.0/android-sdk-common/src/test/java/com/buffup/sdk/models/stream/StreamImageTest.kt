// package com.buffup.sdk.models.stream
//
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class StreamImageTest {
//
//    @Test
//    fun `should return StreamImage`() {
//
//        val streamImageResponse = mutableMapOf<Int, BuffImageResponse>().apply {
//            put(0, BuffImageResponse("id0", "key0", "url0"))
//            put(1, BuffImageResponse("id1", "key1", "url1"))
//            put(2, BuffImageResponse("id2", "key2", "url2"))
//        }
//
//        val streamImage = streamImageResponse.toStreamImage()
//
//        assertEquals(streamImageResponse[0]?.url, streamImage?.urlMdpi)
//        assertEquals(streamImageResponse[1]?.url, streamImage?.urlXhdpi)
//        assertEquals(streamImageResponse[2]?.url, streamImage?.urlXxhdpi)
//    }
//
//    @Test
//    fun `if map size is less than 3 then should return null`() {
//
//        val streamImageResponse = mutableMapOf<Int, BuffImageResponse>().apply {
//            put(0, BuffImageResponse("id0", "key0", "url0"))
//            put(1, BuffImageResponse("id1", "key1", "url1"))
//        }
//
//        val streamImage = streamImageResponse.toStreamImage()
//
//        assert(streamImage == null)
//    }
// }
