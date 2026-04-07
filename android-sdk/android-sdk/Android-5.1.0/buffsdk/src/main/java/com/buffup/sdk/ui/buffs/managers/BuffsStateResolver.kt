package com.buffup.sdk.ui.buffs.managers

import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled

internal interface BuffsStateResolver {
    fun showPendingBuff()
    fun hideBuff(didTimeOut: Boolean, errorCode: Int?, sendAnswer: Boolean, votedInSeconds: Int)
    fun sendAnswer()
    fun displayLiveStats()
    fun showBuff(buff: AnyBuffCompiled)
}
