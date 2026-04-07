package com.buffup.sdk.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.buffup.sdk.common.extensions.clearFocusOnKeyboardDismiss
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.HighLightColor

@Composable
internal fun SimpleTextField(
    modifier: Modifier = Modifier,
    value: String,
    onChange: (String) -> Unit = {},
    singleLine: Boolean = true,
    backGroundColor: Color = MaterialTheme.colors.background,
    borderColor: Color = HighLightColor,
    textStyle: TextStyle = MaterialTheme.typography.subtitle2.copy(
        textAlign = TextAlign.Start,
        color = MaterialTheme.colors.onBackground
    ),
    colorBrush: Brush = SolidColor(Color.Black),
    readOnly: Boolean = false,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit =
        { innerTextField ->
            Box(
                modifier = Modifier.padding(4.dp),
            ) {
                innerTextField()
            }
        },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    direction: ProvidedValue<LayoutDirection> = LocalLayoutDirection provides LayoutDirection.Ltr,
    cornerRadius: Dp = 4.dp,
    borderCornerRadius: Dp = 4.dp,
    borderSize: Dp = 2.dp,
) {
    RawTextField(
        modifier = modifier
            .clearFocusOnKeyboardDismiss()
            .background(
                color = backGroundColor,
                RoundedCornerShape(cornerRadius)
            )
            .border(
                borderSize, color = borderColor,
                RoundedCornerShape(borderCornerRadius)
            ),
        value = value,
        readOnly = readOnly,
        singleLine = singleLine,
        colorBrush = colorBrush,
        textStyle = textStyle,
        onChange = onChange,
        decorationBox = decorationBox,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        direction = direction,
    )
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun RawTextField(
    modifier: Modifier,
    value: String,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    colorBrush: Brush = SolidColor(BuffTheme.colors.floatingPanel.default.text),
    textStyle: TextStyle = MaterialTheme.typography.subtitle2.copy(
        textAlign = TextAlign.Start,
        color = BuffTheme.colors.floatingPanel.default.text
    ),
    onChange: (String) -> Unit,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit = { innerTextField ->
        Box(modifier = Modifier) { innerTextField() }
    },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    direction: ProvidedValue<LayoutDirection> = LocalLayoutDirection provides LayoutDirection.Ltr,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val actions = keyboardActions ?: KeyboardActions(
        onDone = { keyboardController?.hide() },
    )

    CompositionLocalProvider(direction) {
        BasicTextField(
            modifier = modifier,
            value = value,
            onValueChange = onChange,
            singleLine = singleLine,
            enabled = enabled,
            readOnly = readOnly,
            keyboardActions = actions,
            textStyle = textStyle,
            cursorBrush = colorBrush,
            keyboardOptions = keyboardOptions,
            decorationBox = decorationBox,
            interactionSource = interactionSource,
            visualTransformation = visualTransformation,
        )
    }
}
