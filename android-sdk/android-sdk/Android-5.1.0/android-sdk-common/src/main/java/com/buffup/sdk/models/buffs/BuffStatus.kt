package com.buffup.sdk.models.buffs

internal enum class BuffStatus(val statusCode: Int) {
    QUESTION(2),
    EXPIRED_REPORT(3),
    ANSWER_REPORT(4),
    ANNOUNCEMENT(5),
    STREAM_WINNER_ANNOUNCEMENT(6);

    companion object {
        private val map = values().associateBy(BuffStatus::statusCode)
        fun fromCode(statusCode: Int) = map[statusCode]
    }
}

internal enum class BuffType(val statusCode: Int) {
    PREDICTION(1),
    QUIZ(2),
    POLL(3),
    SLIDER(4),
    ANNOUNCEMENT(5),
    STREAM_WINNER_ANNOUNCEMENT(6),
    STAR_RATING(7),
    POPULAR_VOTE(8);

    companion object {
        private val map = values().associateBy(BuffType::statusCode)
        fun fromCode(statusCode: Int) = map[statusCode]
    }
}
