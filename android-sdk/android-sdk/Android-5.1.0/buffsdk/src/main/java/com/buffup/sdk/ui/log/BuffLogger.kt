package com.buffup.sdk.ui.log

import com.buffup.sdk.BuffSdk

object BuffLogger {

    private var listener: BuffLogListener? = null

    fun log(message: String) {
        if (BuffSdk.isDebugModeEnabled) {
            listener?.onLog(message)
        }
    }

    fun subscribe(listener: BuffLogListener) {
        this.listener = listener
    }

}

fun interface BuffLogListener {
    fun onLog(message: String)
}
