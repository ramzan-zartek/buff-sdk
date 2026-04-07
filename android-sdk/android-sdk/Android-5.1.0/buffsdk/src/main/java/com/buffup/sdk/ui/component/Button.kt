package com.buffup.sdk.ui.component

import android.widget.Button
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonColors
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

internal enum class ActionButtonStates {
    LOADING, SUCCESS, FAILED
}

@Preview
@Composable
internal fun ActionButtonPreview() {
    ActionButton("text", state = ActionButtonStates.LOADING) {
    }
}

@Composable
internal fun ActionButton(
    text: String,
    modifier: Modifier = Modifier,
    colors: ButtonColors = BuffButtonDefaults.primaryButtonColors(),
    state: ActionButtonStates = ActionButtonStates.SUCCESS,
    enabled: Boolean = true,
    textStyle: TextStyle = BuffButtonDefaults.primaryButtonTextStyle(enabled),
    onClick: () -> Unit,
) = Button(
    modifier = modifier,
    enabled = if (state == ActionButtonStates.LOADING) false else enabled,
    onClick = onClick,
    shape = RoundedCornerShape(4.dp),
    colors = colors,
) {
    Text(
        text = text,
        style = textStyle,
    )
}

@Composable
internal fun ActionButtonVariant(
    text: String,
    modifier: Modifier = Modifier,
    colors: ButtonColors = BuffButtonDefaults.secondaryButtonColors(),
    textStyle: TextStyle = BuffButtonDefaults.secondaryTextStyle(),
    onClick: () -> Unit,
) {
    Button(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        colors = colors
    ) {
        Text(
            text = text,
            style = textStyle,
        )
    }
}

@Composable
internal fun RowScope.ButtonSwitch(
    option: SwitchOption,
    optionVariant: SwitchOption,
    orderReverse: Boolean = false,
) {
    if (orderReverse) {
        ActionButtonVariant(
            text = optionVariant.text,
            modifier = optionVariant.modifier
        ) {
            optionVariant.action.invoke()
        }
        ActionButton(
            text = option.text,
            modifier = option.modifier
        ) {
            option.action.invoke()
        }
    } else {
        ActionButton(
            text = option.text,
            modifier = option.modifier
        ) {
            option.action.invoke()
        }
        ActionButtonVariant(
            text = optionVariant.text,
            modifier = optionVariant.modifier
        ) {
            optionVariant.action.invoke()
        }
    }
}

@Composable
internal fun ActionImageButton(
    modifier: Modifier = Modifier,
    backgroundShape: Shape = RoundedCornerShape(4.dp),
    colors: ButtonColors = BuffButtonDefaults.tertiaryButtonColors(),
    imageModifier: Modifier = Modifier,
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Button(
        modifier = modifier.then(Modifier.size(24.dp)),
        onClick = onClick,
        shape = backgroundShape,
        contentPadding = PaddingValues(),
        colors = colors,
    ) {
        Image(
            modifier = imageModifier.then(Modifier.size(12.dp)),
            painter = painter,
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(colors.contentColor(enabled = true).value),
        )
    }
}

internal data class SwitchOption(
    val text: String,
    val modifier: Modifier = Modifier,
    val action: () -> Unit,
)
