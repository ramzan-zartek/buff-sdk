package com.buffup.sdk.facade

import com.buffup.sdk.common.stream.StreamInitialData

internal sealed interface GeneralEvent {
    class EnableEvent(val enable: Boolean) : GeneralEvent

    class ShowEvent(val show: Boolean) : GeneralEvent

    class StreamStartedEvent(
        val data: StreamInitialData
    ) : GeneralEvent

    object StreamEndedEvent : GeneralEvent
}
