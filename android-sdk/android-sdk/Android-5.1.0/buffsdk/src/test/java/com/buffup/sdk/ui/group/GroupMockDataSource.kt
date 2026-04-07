// package com.buffup.sdk.ui.group
//
// import com.buffup.sdk.data.api.models.DataResponse
// import com.buffup.sdk.data.api.models.MetadataResponse
// import com.buffup.sdk.data.api.models.group.GroupDataResponse
// import com.buffup.sdk.data.api.models.group.GroupResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardDataResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardRankUserResponse
// import com.buffup.sdk.data.api.models.leaderboard.LeaderBoardResponse
//
// internal object GroupMockDataSource {
//
//    fun generateGroupResponse(
//        id: String = "group_id",
//        isLocked: Boolean = false
//    ) = DataResponse(
//        GroupDataResponse(
//            GroupResponse(
//                id = id,
//                inviteCode = if (isLocked) null else "ZXCVBN",
//                name = "Test",
//                ownerId = "owner_id",
//                membersCount = 2,
//                createdAt = null,
//                updatedAt = null,
//                isOwner = true,
//                isLocked = false
//            )
//        )
//    )
//
//    fun getTestResponse() = LeaderBoardResponse(
//        LeaderBoardDataResponse(
//            mutableListOf<LeaderBoardRankUserResponse>().apply {
//                add(LeaderBoardRankUserResponse(1, 8, 3, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(0, 10, 2, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(2, 14, 1, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(3, 7, 4, "", "", "", "", ""))
//                add(LeaderBoardRankUserResponse(4, 6, 5, "", "", "", "", ""))
//            },
//            LeaderBoardRankUserResponse(0, 10, 2, "", "", "", "", "")
//        ),
//        MetadataResponse(null, null)
//    )
// }
