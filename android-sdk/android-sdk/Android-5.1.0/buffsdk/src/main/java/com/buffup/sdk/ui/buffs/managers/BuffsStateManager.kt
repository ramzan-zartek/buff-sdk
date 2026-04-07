package com.buffup.sdk.ui.buffs.managers

internal interface BuffsStateManager {
    fun onCleared() {}
    fun onBuffClosed(byUser: Boolean = false)
}
