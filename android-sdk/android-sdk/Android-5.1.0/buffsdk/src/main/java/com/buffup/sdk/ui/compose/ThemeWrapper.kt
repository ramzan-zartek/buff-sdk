package com.buffup.sdk.ui.compose

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.theme.*

@Composable
internal fun ThemeWrapper(
    content: @Composable () -> Unit,
) {
    ThemeWrapper(
        themeDataObservable = MutableLiveData(ThemeData.Default),
        content = content,
    )
}

@Composable
internal fun ThemeWrapper(
    themeDataObservable: LiveData<ThemeData>,
    displaySize: DisplaySize = getDisplaySizeByScreenSize(),
    content: @Composable () -> Unit,
) {
    var orientation by remember { mutableStateOf(Configuration.ORIENTATION_PORTRAIT) }
    val configuration = LocalConfiguration.current
    // If our configuration changes then this will launch a new coroutine scope for it
    LaunchedEffect(configuration) {
        // Save any changes to the orientation value on the configuration object
        snapshotFlow {
            configuration.orientation
        }
            .collect {
                orientation = it
            }
    }
    val themeData by themeDataObservable.observeAsState(initial = ThemeData.Default)
    BuffTheme(
        themeData = themeData,
        displaySize = displaySize,
        orientation = configuration.orientation
    ) {
        MaterialTheme(
            colors = BuffTheme.colors.materialColors(isDarkTheme = false),
            typography = BuffTheme.typography.materialTypography(),
            content = content,
        )
    }
}
