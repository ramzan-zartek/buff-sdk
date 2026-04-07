package com.buffup.sdk.ui.compose.topContainer.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.clearFocusOnKeyboardDismiss
import com.buffup.sdk.ui.component.ActionImageButton
import com.buffup.sdk.ui.component.RawTextField
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun BoxOutlinedTextField(
    modifier: Modifier = Modifier,
    label: String?,
    hint: String? = null,
    value: String,
    error: String? = null,
    readOnly: Boolean = false,
    isEditable: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onEdit: () -> Unit,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = BuffTheme.typography.sdk.caption.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        val interactionSource = remember { MutableInteractionSource() }
        val interaction by interactionSource.interactions.collectAsState(initial = null)

        val borderColor: Color
        val borderStroke: Dp
        val backgroundColor: Color = BuffTheme.colors.floatingPanel.textField
        when {
            !error.isNullOrBlank() -> {
                borderColor = BuffTheme.colors.floatingPanel.semantic.error
                borderStroke = 1.dp
            }
            interaction is PressInteraction.Release -> {
                borderColor = BuffTheme.colors.floatingPanel.accent.default.background
                borderStroke = 1.dp
            }
            else -> {
                borderColor = Color.Transparent
                borderStroke = 0.dp
            }
        }
        Row(
            modifier = Modifier
                .border(
                    width = borderStroke,
                    color = borderColor,
                    shape = RoundedCornerShape(4.dp),
                )
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(4.dp),
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(4.dp))
            RawTextField(
                modifier = Modifier
                    .weight(weight = 1F)
                    .height(32.dp)
                    .padding(0.dp)
                    .clearFocusOnKeyboardDismiss()
                    .focusRequester(focusRequester)
                    .focusable(),
                value = value,
                enabled = !readOnly,
                readOnly = readOnly,
                onChange = onValueChange,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                colorBrush = SolidColor(BuffTheme.colors.floatingPanel.default.text),
                singleLine = true,
                interactionSource = interactionSource,
                textStyle = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 16.8.sp,
                    textAlign = TextAlign.Start,
                ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isBlank() && !hint.isNullOrBlank()) {
                            Text(
                                text = hint,
                                style = BuffTheme.typography.sdk.body.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    lineHeight = 16.8.sp,
                                ),
                                color = BuffTheme.colors.floatingPanel.default.text,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (isEditable) {
                if (readOnly) {
                    ActionImageButton(
                        painter = painterResource(R.drawable.sportbuff_ic_edit),
                        contentDescription = dynamicStringResource(id = R.string.settings_edit),
                        onClick = onEdit,
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ActionImageButton(
                            painter = painterResource(R.drawable.sportbuff_ic_check_mark),
                            contentDescription = dynamicStringResource(id = R.string.settings_edit),
                            onClick = { onSubmit(value) },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        ActionImageButton(
                            painter = painterResource(R.drawable.sportbuff_ic_cross),
                            contentDescription = dynamicStringResource(id = R.string.settings_edit),
                            onClick = onCancel,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
        if (!error.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            TextMessageError(
                message = error,
                imageResId = R.drawable.sportbuff_ic_info,
                imageContentDescription = dynamicStringResource(id = R.string.general_info)
            )
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BoxOutlinedTextFieldPreview() {
    val focusRequester = remember { FocusRequester() }
    ThemeWrapper {
        GradientCard {
            Column(
                modifier = Modifier.width(300.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BoxOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Email",
                    value = "abc@test.com",
                    error = null,
                    readOnly = false,
                    focusRequester = focusRequester,
                    onValueChange = {},
                    onEdit = {},
                    onSubmit = {},
                    onCancel = {},
                )
                Spacer(modifier = Modifier.height(4.dp))
                BoxOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Email",
                    value = "abc@test,com",
                    error = "Please enter a valid email",
                    readOnly = true,
                    focusRequester = focusRequester,
                    onValueChange = {},
                    onEdit = {},
                    onSubmit = {},
                    onCancel = {},
                )
            }
        }
    }
}
