package com.buffup.sdk.ui.theme

import androidx.compose.runtime.*
import com.buffup.sdk.models.themes.ThemeData

@Composable
internal fun BuffTheme(
    themeData: ThemeData,
    displaySize: DisplaySize,
    orientation: Int,
    content: @Composable () -> Unit,
) {
    val themeValues = BuffTheme.getValues(
        rememberedThemeData = themeData,
        rememberedDisplaySize = displaySize,
        orientation = orientation
    )
    CompositionLocalProvider(*themeValues) { content() }
}

internal object BuffTheme {
    private val localTheme = compositionLocalOf {
        ThemeData.Default.createThemeWithDefaultOptions()
    }
    private val theme: Theme
        @Composable
        @ReadOnlyComposable
        get() = localTheme.current
    val dimens: Dimens
        @Composable
        @ReadOnlyComposable
        get() = theme.dimens
    val dimensForExpandedBuff: Dimens
        @Composable
        @ReadOnlyComposable
        get() = theme.dimensForExpandedBuff
    internal val colors: Colors
        @Composable
        @ReadOnlyComposable
        get() = theme.colors
    val textUnits: TextUnits
        @Composable
        @ReadOnlyComposable
        get() = theme.textUnits
    val textUnitsForExpandedBuff: TextUnits
        @Composable
        @ReadOnlyComposable
        get() = theme.textUnitsForExpandedBuff
    internal val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = theme.typography

    @Composable
    fun getValues(
        rememberedThemeData: ThemeData,
        rememberedDisplaySize: DisplaySize,
        orientation: Int
    ): Array<ProvidedValue<*>> = arrayOf(
        localTheme provides rememberedThemeData.createThemeWithOptions(
            displaySize = rememberedDisplaySize,
            orientation = orientation
        ),
    )
}
