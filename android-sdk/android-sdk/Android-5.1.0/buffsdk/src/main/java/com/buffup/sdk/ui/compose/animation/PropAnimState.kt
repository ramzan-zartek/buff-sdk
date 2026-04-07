package com.buffup.sdk.ui.compose.animation

internal enum class PropAnimState {
    /**
     * Before animation, delaying state
     */
    IDLE,

    /**
     * After animation, final state
     */
    DISPLAY,

    /**
     * During animation, animating state
     */
    ANIMATE;
}
