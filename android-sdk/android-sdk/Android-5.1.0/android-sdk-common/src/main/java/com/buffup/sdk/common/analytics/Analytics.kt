package com.buffup.sdk.common.analytics

import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled

internal interface Analytics {

    fun track(eventName: String, eventParam: EventParam? = null)

    fun add(eventName: String)

    fun setUserId(id: String, isPassportUser: Boolean)

    fun setClient(clientAccount: String)

    fun setStreamID(id: String)

    fun trackBuff(
        buff: AnyBuffCompiled,
        ignored: Boolean,
        didUserClose: Boolean,
        visibleTime: Long,
        errorCode: Int?,
        isLoggedIn: Boolean,
        votedInSeconds: Int
    )

    fun trackAnnouncement(
        buff: AnyBuffCompiled,
        didUserClose: Boolean,
        didUserClickLink: Boolean,
        visibleTime: Long,
    )

    companion object {
        internal const val BUFF_SHOWN = "voteables.displayed"

        internal const val ANNOUNCEMENT_SHOWN = "announcements.displayed"

        internal const val LINK_URL = "link.URL"
        internal const val LINK_CLICKED = "link.Clicked"

        internal const val SNOOZE_ACTIVATED = "snooze.Activated"
        internal const val SNOOZE_DEACTIVATED = "snooze.Deactivated"

        internal const val MUTE_ACTIVATED = "mute.Activated"
        internal const val MUTE_DEACTIVATED = "mute.Deactivated"

        internal const val LANGUAGE_CHANGED: String = "language.changed"
        internal const val LANGUAGE: String = "language"

        internal const val REACTIONS_TRIGGERED = "reactions.triggered"
        internal const val REACTIONS_SNOOZED = "reactions.snoozed"
        internal const val REACTION_ID = "reactionId"
        internal const val REACTION_SNOOZE_DISABLED = "disabled"

        internal const val ID = "id"
        internal const val TYPE = "type"
        internal const val ANSWERS = "answers"
        internal const val DISMISS = "dismiss"
        internal const val BUFFIGNORE = "ignore"
        internal const val SPONSORED = "sponsored"
        internal const val SPONSORED_LINK_URL = "sponsored.link.URL"
        internal const val SPONSORED_LINK_CLICKED = "sponsored.link.Clicked"
        internal const val ERROR = "error"
        internal const val MISSEDBUFFS = "missedBuffs"
        internal const val SNOOZEDTIME = "SnoozedTime"
        internal const val STREAM_STARTED = "stream.Started"
        internal const val STREAMID = "streamId"
        internal const val MENU_SHOWN = "menu.shown"
        internal const val CENTRIFUGO_DISCONNECTEZD = "socket.Disconnected"
        internal const val PROFILE_VIEWED = "profile.viewed"
        internal const val VISIBLE_TIME = "duration"
        internal const val IMAGE_ATTACHED = "image.attached"
        internal const val IS_LOGGED_IN = "loggedIn"
        internal const val VOTED_IN_SECONDS = "votedInSeconds"

        internal const val CHAT_MESSAGE_SEND = "messagesSent"
        internal const val CHAT_WINDOW_SHOWN = "publicChat.shown"
        internal const val CHAT_WINDOW_HIDDEN = "publicChat.hidden"
    }
}

internal class AnalyticsImp(
    private val analyticsProvider: List<Analytics>
) : Analytics {

    override fun track(eventName: String, eventParam: EventParam?) {
        for (item in analyticsProvider) {
            item.track(eventName, eventParam)
        }
    }

    override fun add(eventName: String) {
        for (item in analyticsProvider) {
            item.add(eventName)
        }
    }

    override fun setUserId(id: String, isPassportUser: Boolean) {
        for (item in analyticsProvider) {
            item.setUserId(id, isPassportUser)
        }
    }

    override fun setClient(clientAccount: String) {
        for (item in analyticsProvider) {
            item.setClient(clientAccount)
        }
    }

    override fun setStreamID(id: String) {
        for (item in analyticsProvider) {
            item.setStreamID(id)
        }
    }

    override fun trackBuff(
        buff: AnyBuffCompiled,
        ignored: Boolean,
        didUserClose: Boolean,
        visibleTime: Long,
        errorCode: Int?,
        isLoggedIn: Boolean,
        votedInSeconds: Int
    ) {
        for (item in analyticsProvider) {
            item.trackBuff(
                buff,
                ignored,
                didUserClose,
                visibleTime,
                errorCode,
                isLoggedIn,
                votedInSeconds
            )
        }
    }

    override fun trackAnnouncement(
        buff: AnyBuffCompiled,
        didUserClose: Boolean,
        didUserClickLink: Boolean,
        visibleTime: Long
    ) {
        for (item in analyticsProvider) {
            item.trackAnnouncement(buff, didUserClose, didUserClickLink, visibleTime)
        }
    }
}
