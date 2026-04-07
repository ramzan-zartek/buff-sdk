package com.buffup.sdk.common

import org.koin.core.component.KoinComponent

internal class ChannelFactory : KoinComponent {
    fun getChannels(gameId: String, clientName: String) = listOf(
        getDataChannel(gameId, clientName)
    )

    private fun getDataChannel(gameId: String, clientName: String) = "broadcaster.${clientName.lowercase()}.games.$gameId"
}
