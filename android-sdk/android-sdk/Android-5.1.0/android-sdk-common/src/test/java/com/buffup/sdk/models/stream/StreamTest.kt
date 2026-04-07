// package com.buffup.sdk.models.stream
//
// import com.buffup.sdk.data.api.models.stream.StreamResponse
// import org.joda.time.DateTime
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class StreamTest {
//
//    @Test
//    fun `should return Stream`() {
//
//        val streamResponse = StreamResponse(
//            id = 0,
//            providerId = "providerId",
//            title = "testTitle",
//            description = "testDescription",
//            url = "testUrl",
//            endAt = DateTime.now().plusHours(2),
//            background = listOf("background"),
//            logo = "logo",
//            clientId = 234,
//            liveAt = DateTime.now().minusHours(2),
//            livedAt = DateTime.now().minusHours(2),
//            stoppedAt = null,
//            published = true,
//            sport = "sport",
//            userId = 980,
//            subtitle = "subtitle",
//            tags = "aa, bb",
//            languages = listOf(
//                Language(id = 0, code = "en", title = "English"),
//                Language(id = 1, code = "pt", title = "Portuguese")
//            )
//        )
//        val stream = streamResponse.toDomainModel()
//
//        assertEquals(streamResponse.id, stream?.id)
//        assertEquals(streamResponse.title, stream?.title)
//        assertEquals(streamResponse.description, stream?.description)
//        assertEquals(streamResponse.url, stream?.url)
//        assertEquals(null, stream?.stoppedAt)
//        assertEquals(streamResponse.endAt?.millis, stream?.endAt)
//        assertEquals(streamResponse.background, stream?.background)
//        assertEquals(streamResponse.logo, stream?.logo)
//    }
// }
