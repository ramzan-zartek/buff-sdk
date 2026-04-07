package com.buffup.sdk.common.extensions

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.buffup.sdk.ui.compose.angledGradientBackground
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient
import com.buffup.sdk.ui.theme.HighLightColor
import com.buffup.sdk.ui.theme.colors
import com.google.accompanist.insets.LocalWindowInsets
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.placeholder
import com.google.accompanist.placeholder.shimmer

@Suppress("ModifierFactoryUnreferencedReceiver")
internal fun Modifier.getPlaceHolder(
    isLoading: Boolean,
    shape: Shape = RoundedCornerShape(4.dp),
    highlightColor: Color = HighLightColor,
): Modifier = composed {
    this.placeholder(
        visible = isLoading,
        color = BuffTheme.colors.floatingPanel.friends.background,
        shape = shape,
        highlight = PlaceholderHighlight.shimmer(
            highlightColor = highlightColor,
        ),
    )
}

@Suppress("ModifierFactoryUnreferencedReceiver")
fun Modifier.clearFocusOnKeyboardDismiss(): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    var keyboardAppearedSinceLastFocused by remember { mutableStateOf(false) }
    if (isFocused) {
        val imeIsVisible = LocalWindowInsets.current.ime.isVisible
        val focusManager = LocalFocusManager.current
        LaunchedEffect(imeIsVisible) {
            if (imeIsVisible) {
                keyboardAppearedSinceLastFocused = true
            } else if (keyboardAppearedSinceLastFocused) {
                focusManager.clearFocus()
            }
        }
    }
    onFocusEvent {
        if (isFocused != it.isFocused) {
            isFocused = it.isFocused
            if (isFocused) {
                keyboardAppearedSinceLastFocused = false
            }
        }
    }
}

@Suppress("ModifierFactoryUnreferencedReceiver")
internal fun Modifier.gradientBackground(
    gradient: Gradient,
    shape: Shape = RectangleShape,
    /*@FloatRange(from = 0.0, to = 1.0)*/
    alpha: Float = 1.0f,
): Modifier = angledGradientBackground(
    gradient.colors(),
    degrees = gradient.degrees,
    shape = shape,
    alpha = alpha
)
