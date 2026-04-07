package com.buffup.sdk.ui.compose.decor

internal enum class BoxState {
    Collapsed,
    Expanded;
}

internal fun BoxState.invert(): BoxState = when (this) {
    BoxState.Collapsed -> BoxState.Expanded
    BoxState.Expanded -> BoxState.Collapsed
}
