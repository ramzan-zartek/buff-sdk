// package com.buffup.sdk.models.leaderboard
//
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardDataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardRankUserResponse
// import com.buffup.sdk.data.api.models.leaderboard.toDomainModel
// import org.junit.Assert.assertEquals
// import org.junit.Test
//
// internal class LeaderBoardUserTest {
//
//    @Test
//    fun `should return LeaderBoardUser`() {
//
//        val leaderBoardUserResponse =
//            LeaderBoardRankUserResponse(
//                id = 0,
//                points = 12,
//                rank = 1,
//                username = "meUsername",
//                photoUrl = "meUrl",
//                firstName = "meFirstName",
//                lastName = "meLastName",
//                locale = "en"
//            )
//
//        val leaderBoardUser = leaderBoardUserResponse.toDomainModel(false)
//
//        assertEquals(leaderBoardUserResponse.id, leaderBoardUser?.id)
//        assertEquals(leaderBoardUserResponse.points, leaderBoardUser?.points)
//        assertEquals(leaderBoardUserResponse.rank, leaderBoardUser?.rank)
//        assertEquals(leaderBoardUserResponse.username, leaderBoardUser?.userName)
//        assertEquals(leaderBoardUserResponse.photoUrl, leaderBoardUser?.avatarUrl)
//        assertEquals(leaderBoardUserResponse.username, leaderBoardUser?.userName)
//        assertEquals(false, leaderBoardUser?.currentUser)
//    }
//
//    @Test
//    fun `should return sorted list of LeaderBoardUser`() {
//
//        val leaderBoardResponse =
//            LeaderBoardDataResponse(
//                currentUser = LeaderBoardRankUserResponse(
//                    id = 0,
//                    points = 12,
//                    rank = 1,
//                    username = "meUsername",
//                    photoUrl = "meUrl",
//                    firstName = "meFirstName",
//                    lastName = "meLastName",
//                    locale = "en"
//                ),
//                ranking = listOf(
//                    LeaderBoardRankUserResponse(
//                        id = 2,
//                        points = 13,
//                        rank = 3,
//                        username = "testUsername",
//                        photoUrl = "testPhotoUrl",
//                        firstName = "testFirstName",
//                        lastName = "testLastName",
//                        locale = "en"
//                    ),
//                    LeaderBoardRankUserResponse(
//                        id = 3,
//                        points = 36,
//                        rank = 2,
//                        username = "testUsername1",
//                        photoUrl = "testPhotoUrl1",
//                        firstName = "testFirstName1",
//                        lastName = "testLastName1",
//                        locale = "en"
//                    )
//                )
//            )
//        val leaderBoardList = leaderBoardResponse.toDomainModel()
//
//        assertEquals(2, leaderBoardList.size)
//
//        assertEquals(3, leaderBoardList[0].id)
//        assertEquals(false, leaderBoardList[0].currentUser)
//
//        assertEquals(0, leaderBoardList[1].id)
//        assertEquals(true, leaderBoardList[1].currentUser)
//    }
// }
