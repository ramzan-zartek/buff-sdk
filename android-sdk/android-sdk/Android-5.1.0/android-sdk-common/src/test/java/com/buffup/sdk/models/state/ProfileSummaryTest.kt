// package com.buffup.sdk.models.state
//
// import com.buffup.sdk.data.api.models.state.ProfileSummaryResponse
// import com.buffup.sdk.data.api.models.state.toDomainModel
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class ProfileSummaryTest {
//
//    @Test
//    fun `should return ProfileSummary`() {
//
//        val profileSummaryResponse = ProfileSummaryResponse(
//            username = "testUsername",
//            photo = "testPhoto",
//            points = 10,
//            rank = 1,
//            totalBuffs = 34,
//            buffsCorrect = 12,
//            buffsPlayed = 30,
//            buffsResolvable = 20,
//            favoriteTeam = "",
//            favoriteSport = "",
//            firstName = "",
//            lastName = ""
//        )
//
//        val profileSummary = profileSummaryResponse.toDomainModel()
//
//        assertEquals(profileSummaryResponse.username, profileSummary.userName)
//        assertEquals(profileSummaryResponse.photo, profileSummary.avatarUrl)
//        assertEquals(profileSummaryResponse.points, profileSummary.points)
//        assertEquals(profileSummaryResponse.rank, profileSummary.rank)
//        assertEquals(profileSummaryResponse.totalBuffs, profileSummary.totalBuffs)
//        assertEquals(profileSummaryResponse.buffsCorrect, profileSummary.buffsCorrect)
//        assertEquals(profileSummaryResponse.buffsPlayed, profileSummary.buffsPlayed)
//        assertEquals(profileSummaryResponse.buffsResolvable, profileSummary.buffsResolvable)
//    }
// }
