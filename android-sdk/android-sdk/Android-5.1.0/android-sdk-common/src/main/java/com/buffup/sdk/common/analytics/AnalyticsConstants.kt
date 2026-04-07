package com.buffup.sdk.common.analytics

internal object AnalyticsConstants {

    internal object Event {
        const val BUFF_SNOOZED = "buff_snoozed"
        const val BUFF_UNSNOOZED = "buff_unsnoozed"
    }

    internal object EventParam {
        const val MISSED_BUFFS = "missedBuffs"
        const val SHOWN_BUFFS = "numberOfShownBuffs"
        const val STREAM_ID = "streamId"
        const val PROVIDER_ID = "providerId"
    }

    internal object GroupEventParam {

        const val CREATE_GROUP_EVENT = "groups.create"
        const val GROUP_LEFT_EVENT = "groups.leave"
        const val JOIN_GROUP_EVENT = "groups.join"
        const val GROUP_ID = "id"
    }
}
