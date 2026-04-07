package com.buffup.sdk.ui.theme.defaults

import androidx.compose.material.ButtonColors
import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.buffup.sdk.ui.theme.BuffTheme

internal object BuffButtonDefaults {

    @Composable
    internal fun buttonColors(
        backgroundColor: Color = BuffTheme.colors.button.primary.background,
        contentColor: Color = BuffTheme.colors.button.primary.text,
        disabledBackgroundColor: Color = backgroundColor.copy(alpha = 0.38F),
        disabledContentColor: Color = contentColor.copy(alpha = 0.38F)
    ): ButtonColors = ButtonDefaults.buttonColors(backgroundColor, contentColor, disabledBackgroundColor, disabledContentColor)

    @Composable
    internal fun primaryButtonColors() = buttonColors()

    @Composable
    internal fun secondaryButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.secondary.background,
        contentColor = BuffTheme.colors.button.secondary.text
    )

    @Composable
    internal fun tertiaryButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.tertiary.background,
        contentColor = BuffTheme.colors.button.tertiary.text
    )

    @Composable
    internal fun ctaButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.cta.background,
        contentColor = BuffTheme.colors.button.cta.text
    )

    @Composable
    internal fun expandButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.expand.background,
        contentColor = BuffTheme.colors.button.expand.text
    )

    @Composable
    internal fun dangerButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.danger.background,
        contentColor = BuffTheme.colors.button.danger.text
    )

    @Composable
    internal fun announcementButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.announcement.background,
        contentColor = BuffTheme.colors.button.announcement.text
    )

    @Composable
    internal fun shareButtonColors() = buttonColors(
        backgroundColor = BuffTheme.colors.button.share.background,
        contentColor = BuffTheme.colors.button.share.text
    )

    @Composable
    internal fun buttonTextStyle(
        enabled: Boolean = true,
        textColor: Color = BuffTheme.colors.button.primary.text,
        disabledTextColor: Color = textColor.copy(alpha = 0.38F),
        fontWeight: FontWeight = FontWeight.SemiBold,
        textAlign: TextAlign = TextAlign.Center,
    ) = BuffTheme.typography.sdk.button.copy(
        color = if (enabled) textColor else disabledTextColor,
        fontWeight = fontWeight,
        textAlign = textAlign
    )

    @Composable
    internal fun primaryButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(enabled)

    @Composable
    internal fun secondaryTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.secondary.text
    )

    @Composable
    internal fun tertiaryButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.tertiary.text
    )

    @Composable
    internal fun ctaButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.cta.text
    )

    @Composable
    internal fun dangerButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.danger.text
    )

    @Composable
    internal fun announcementButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.announcement.text
    )

    @Composable
    internal fun shareButtonTextStyle(enabled: Boolean = true) = buttonTextStyle(
        enabled = enabled,
        textColor = BuffTheme.colors.button.share.text
    )
}