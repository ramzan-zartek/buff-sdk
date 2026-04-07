package com.buffup.sdk.data.api.models.socket

import com.buffup.sdk.common.mediator.SerializableStringEnum
import com.buffup.sdk.common.mediator.StringEnumValue
import com.buffup.sdk.common.mediator.parseAsEnum

internal enum class SocketEvent {
    @StringEnumValue(value = "games:announcement.open")
    ANNOUNCEMENT_OPEN,

    @StringEnumValue(value = "games:voteable.open")
    VOTEABLE_OPEN,

    @StringEnumValue(value = "games:voteable.close")
    VOTEABLE_CLOSE,

    @StringEnumValue(value = "games:voteable.resolve")
    VOTEABLE_RESOLVE,

    @StringEnumValue(value = "games:game.announce-winners")
    ANNOUNCE_STREAM_WINNER,

    @StringEnumValue(value = "configs:config.updated")
    STREAM_CONFIG_UPDATE,

    @StringEnumValue("groups:group.create")
    GROUP_CREATE,

    @StringEnumValue("groups:group.join")
    GROUP_JOIN,

    @StringEnumValue("groups:group.leave")
    GROUP_LEAVE,

    @StringEnumValue("groups:group.remove")
    GROUP_REMOVED,

    @StringEnumValue("groups:group.unlock")
    GROUP_UNLOCK,

    @StringEnumValue("groups:group.lock")
    GROUP_LOCK,

    @StringEnumValue("groups:group.delete")
    GROUP_DELETE,

    @StringEnumValue("groups:group.member_kick")
    GROUP_MEMBER_KICK,

    @StringEnumValue("groups:group.code_rotate")
    GROUP_CODE_ROTATE,

    @StringEnumValue("winners-announced")
    WINNERS_ANNOUNCED,

    UNSPECIFIED;
}

internal class SocketEventAdapter : SerializableStringEnum<SocketEvent> {
    override fun parse(input: String?): SocketEvent {
        return input.parseAsEnum<SocketEvent>() ?: SocketEvent.UNSPECIFIED
    }
}
