// package com.buffup.sdk.ui.buffs
//
// import com.buffup.sdk.data.api.models.stream.StreamSummaryResponse
// import com.buffup.sdk.models.buffs.*
// import org.joda.time.DateTime
//
// internal object BuffMockDataSource {
//
//    fun generateBuff(
//        participationPoints: Int = 100,
//        buffStatus: BuffStatus = BuffStatus.QUESTION
//    ) = Buff(
//        id = 0,
//        author = "author",
//        image = BuffImage("", "", "", ""),
//        answers = listOf(
//            BuffAnswer.NotResolved(
//                id = 0,
//                title = "",
//                backgroundColor = null,
//                foregroundColor = null,
//                image = null,
//                points = 0
//            ),
//            BuffAnswer.NotResolved(
//                id = 1,
//                title = "",
//                backgroundColor = null,
//                foregroundColor = null,
//                image = null,
//                points = 0
//            )
//        ),
//        priority = 1,
//        expiresAt = DateTime.now().plusHours(10),
//        publishedAt = DateTime.now(),
//        resolvedAt = DateTime.now().plusMinutes(1),
//        type = BuffType.PREDICTION,
//        status = buffStatus,
//        visibleTime = 30,
//        question = "question",
//        participationPoints = participationPoints,
//        playAt = null
//    )
//
//    fun generateStreamSummaryResponse() = StreamSummaryResponse(
//        favoriteSport = null,
//        favoriteTeam = "",
//        firstName = "",
//        lastName = "",
//        photo = "",
//        points = 1,
//        rank = 1,
//        totalBuffs = 3,
//        totalBuffsCorrect = 3,
//        totalBuffsPlayed = 5,
//        totalBuffsResolvable = 5,
//        username = ""
//    )
// }
