package com.buffup.sdk.facade

sealed interface ChatEvent {
    class ShowChat(val show: Boolean): ChatEvent
}
