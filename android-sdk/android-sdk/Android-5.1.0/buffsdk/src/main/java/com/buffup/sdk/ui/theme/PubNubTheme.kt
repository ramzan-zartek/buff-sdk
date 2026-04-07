package com.buffup.sdk.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import com.pubnub.components.chat.ui.component.common.ButtonThemeDefaults
import com.pubnub.components.chat.ui.component.common.InputThemeDefaults
import com.pubnub.components.chat.ui.component.common.ShapeThemeDefaults.shape
import com.pubnub.components.chat.ui.component.common.TextThemeDefaults
import com.pubnub.components.chat.ui.component.common.ThemeDefaults
import com.pubnub.components.chat.ui.component.common.ThemeDefaults.message
import com.pubnub.components.chat.ui.component.message.MessageListTheme

@Composable
internal fun PubNubThemeWrapper(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = BuffTheme.colors.pubNubThemeColors(),
        typography = BuffTheme.typography.pubNubThemeTypography(),
        content = content,
    )
}

@Composable
private fun Colors.pubNubThemeColors() = MaterialTheme.colors.copy(
    primary = floatingPanel.accent.default.background,
    primaryVariant = floatingPanel.accent.default.background,
    background = floatingPanel.default.background.solid(),
    surface = floatingPanel.default.background.solid(),
    error = floatingPanel.semantic.error,
    onPrimary = floatingPanel.accent.default.text,
    onBackground = floatingPanel.default.text,
    onSurface = floatingPanel.default.text,
    onError = shades.white
)

@Composable
private fun Typography.pubNubThemeTypography() = MaterialTheme.typography.copy(
    subtitle1 = MaterialTheme.typography.subtitle1.copy(
        fontSize = 12.sp,
        fontStyle = FontStyle.Normal,
        fontWeight = FontWeight.Normal,
        letterSpacing = TextUnit.Unspecified,
        lineHeight = 20.sp,
        textAlign = null,
    ),
    body1 = MaterialTheme.typography.body1.copy(
        fontSize = 14.sp,
        fontStyle = FontStyle.Normal,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = TextUnit.Unspecified,
        lineHeight = 14.sp,
        textAlign = null,
    ),
)

@Composable
internal fun BuffTheme.messageListTheme(): MessageListTheme {
    val messageTheme = message(
        modifier = Modifier
            .padding(12.dp, 0.dp)
            .fillMaxWidth(),
        profileImage = ThemeDefaults.profileImage(Modifier.size(0.dp)),
        title = TextThemeDefaults.text(
            color = colors.floatingPanel.default.text,
            fontSize = 12.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Bold,
            fontFamily = typography.sdk.fontFamily,
            letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
            textDecoration = null,
            lineHeight = 12.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        ),
        text = TextThemeDefaults.text(
            color = colors.floatingPanel.default.text,
            fontSize = 14.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            fontFamily = typography.sdk.fontFamily,
            letterSpacing = TextUnit.Unspecified,
            textDecoration = null,
            lineHeight = 14.sp,
        ),
        date = TextThemeDefaults.text(
            modifier = Modifier.paddingFromBaseline(bottom = 4.sp),
            color = colors.floatingPanel.default.text.copy(alpha = 0.6F),
            fontSize = 10.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.SemiBold,
            fontFamily = typography.sdk.fontFamily,
            lineHeight = 10.sp,
            textDecoration = null,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        ),
        shape = shape(
            shape = RectangleShape,
            padding = PaddingValues(start = 0.dp, top = 2.dp, end = 0.dp, bottom = 0.dp),
            color = Color.Transparent,
        )
    )
    return ThemeDefaults.messageList(
        message = messageTheme,
        messageOwn = messageTheme,
    )
}

@Composable
internal fun BuffTheme.messageInputTheme() = ThemeDefaults.messageInput(
    modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 24.dp, max = 80.dp)
        .padding(start = 8.dp, top = 0.dp, end = 8.dp, bottom = 8.dp),
    input = InputThemeDefaults.input(
        shape = RoundedCornerShape(size = 20.dp),
        colors = TextFieldDefaults.textFieldColors(
            textColor = Color(color = 0xFF191C1F),
            backgroundColor = Color(color = 0xFFFFFFFF),
            placeholderColor = Color(color = 0xFF959DA5),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
    ),
    button = ButtonThemeDefaults.button(
        modifier = Modifier.heightIn(min = 24.dp),
        colors = BuffButtonDefaults.primaryButtonColors(),
        text = TextThemeDefaults.text(
            color = colors.button.primary.text,
            style = typography.sdk.button,
        ),
        contentPadding = PaddingValues(start = 4.dp, top = 2.dp, end = 4.dp, bottom = 2.dp),
    ),
)
