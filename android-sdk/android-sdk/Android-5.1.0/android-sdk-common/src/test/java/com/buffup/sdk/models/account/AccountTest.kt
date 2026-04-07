// package com.buffup.sdk.models.account
//
// import com.buffup.sdk.data.api.models.account.AccountResponse
// import com.buffup.sdk.data.api.models.account.toDomainModel
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class AccountTest {
//
//    @Test
//    fun `should return Account object`() {
//
//        val accountResponse = AccountResponse(
//            id = 0,
//            firstName = "firstName",
//            lastName = "lastName",
//            userName = "userName",
//            photo = "photo",
//            globalRank = 1,
//            rank = 1,
//            points = 90,
//            locale = "en",
//            public = true,
//            following = 10,
//            followers = 11,
//            followRequests = 12,
//            favoriteTeam = "team",
//            favoriteSport = "sport",
//            email = "email"
//        )
//        val account = accountResponse.toDomainModel()
//
//        assertEquals(accountResponse.id, account?.id)
//        assertEquals(accountResponse.firstName, account?.firstName)
//        assertEquals(accountResponse.lastName, account?.lastName)
//        assertEquals(accountResponse.userName, account?.userName)
//        assertEquals(accountResponse.photo, account?.photo)
//        assertEquals(accountResponse.globalRank, account?.globalRank)
//        assertEquals(accountResponse.points, account?.points)
//        assertEquals(accountResponse.locale, account?.locale)
//        assertEquals(accountResponse.public, account?.public)
//        assertEquals(accountResponse.following, account?.following)
//        assertEquals(accountResponse.followers, account?.followers)
//        assertEquals(accountResponse.followRequests, account?.followRequests)
//        assertEquals(accountResponse.favoriteTeam, account?.favoriteTeam)
//        assertEquals(accountResponse.favoriteSport, account?.favoriteSport)
//        assertEquals(accountResponse.email, account?.email)
//    }
// }
