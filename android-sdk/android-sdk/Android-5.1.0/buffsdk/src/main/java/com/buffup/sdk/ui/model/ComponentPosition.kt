package com.buffup.sdk.ui.model

import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment

internal data class ComponentPosition(
    val horizontalAlignment: HorizontalAlignment,
    val verticalAlignment: VerticalAlignment,
    val horizontalOffset: Float,
    val verticalOffset: Float
)