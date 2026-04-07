package com.buffup.sdk.common.view

import android.view.MotionEvent
import android.view.View

internal object NoopClickConsumer : View.OnTouchListener {
    override fun onTouch(v: View?, event: MotionEvent?): Boolean {
        return true
    }
}
