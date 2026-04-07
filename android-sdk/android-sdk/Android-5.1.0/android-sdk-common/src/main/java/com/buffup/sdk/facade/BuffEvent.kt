package com.buffup.sdk.facade

internal sealed interface BuffEvent {
    class ProvideSyncEvent(
        val timeStamp: Long
    ) : BuffEvent

    class SetBuffSoundVolumeEvent(
        val volume: Int
    ) : BuffEvent

    class ShowQrEvent(
        val duration: Int
    ) : BuffEvent

    class SnoozeBuffsEvent(
        val snooze: Boolean
    ) : BuffEvent
}