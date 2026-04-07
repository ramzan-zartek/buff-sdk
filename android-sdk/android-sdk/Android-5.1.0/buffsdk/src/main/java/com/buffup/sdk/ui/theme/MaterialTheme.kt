package com.buffup.sdk.ui.theme

import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable

@Composable
internal fun Colors.materialColors(isDarkTheme: Boolean): androidx.compose.material.Colors {
    val materialPrimary = floatingPanel.accent.default.background
    val materialPrimaryVariant = floatingPanel.accent.default.background
    val materialSecondary = floatingPanel.vip.accent.background
    val materialSecondaryVariant = floatingPanel.vip.accent.background
    val materialBackground = floatingPanel.default.background
    val materialSurface = floatingPanel.default.background
    val materialError = floatingPanel.semantic.error
    val materialOnPrimary = floatingPanel.accent.default.text
    val materialOnSecondary = floatingPanel.vip.accent.text
    val materialOnBackground = floatingPanel.default.text
    val materialOnSurface = floatingPanel.default.text
    val materialOnError = shades.white

    return if (isDarkTheme) darkColors(
        primary = materialPrimary,
        primaryVariant = materialPrimaryVariant,
        secondary = materialSecondary,
        secondaryVariant = materialSecondaryVariant,
        background = materialBackground.solid(),
        surface = materialSurface.solid(),
        error = materialError,
        onPrimary = materialOnPrimary,
        onSecondary = materialOnSecondary,
        onBackground = materialOnBackground,
        onSurface = materialOnSurface,
        onError = materialOnError,
    ) else lightColors(
        primary = materialPrimary,
        primaryVariant = materialPrimaryVariant,
        secondary = materialSecondary,
        secondaryVariant = materialSecondaryVariant,
        background = materialBackground.solid(),
        surface = materialSurface.solid(),
        error = materialError,
        onPrimary = materialOnPrimary,
        onSecondary = materialOnSecondary,
        onBackground = materialOnBackground,
        onSurface = materialOnSurface,
        onError = materialOnError,
    )
}
