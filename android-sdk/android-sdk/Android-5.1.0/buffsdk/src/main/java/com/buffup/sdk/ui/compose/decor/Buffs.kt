package com.buffup.sdk.ui.compose.decor

import android.graphics.Bitmap
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.buffs.data.QuestionBuffCompiled
import com.buffup.sdk.ui.buffs.data.SliderBuffCompiled
import com.buffup.sdk.ui.compose.buff.BuffCompose
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.isRTL
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.isInPortraitMode
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun BoxScope.Buffs(
    buffsViewModel: BuffsViewModel,
    leaderBoardViewModel: LeaderBoardViewModel,
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel,
    streamViewModel: StreamViewModel,
    buffsContainerVisibilityState: State<Boolean>,
    buffsMarginsState: State<PercentageMargins>,
    buffsHorizontalAlignmentState: State<HorizontalAlignment>,
    buffsVerticalAlignmentState: State<VerticalAlignment>,
    shareIsVisibleState: State<Boolean>,
    isSecondScreen: Boolean = false,
    onSignInClicked: () -> Unit,
    onEmailEditRequested: () -> Unit,
    onFriendsPageRequested: () -> Unit,
    onLanguagesPageRequested: () -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?, title: String) -> Unit)? = null
) {
    val buffsContainerVisible by buffsContainerVisibilityState
    if (!buffsContainerVisible) return

    val buffsMargins by buffsMarginsState
    val horizontalState by buffsHorizontalAlignmentState
    val verticalAlignment by buffsVerticalAlignmentState
    val horizontalAlignment = if (isRTL()) horizontalState.reverse() else horizontalState
    val isInPortraitMode = isInPortraitMode()
    val containerAlignment: Alignment = when {
        isInPortraitMode -> {
            if (verticalAlignment == VerticalAlignment.TOP) {
                Alignment.TopCenter
            } else {
                Alignment.BottomCenter
            }
        }
        horizontalAlignment == HorizontalAlignment.RIGHT -> {
            if (verticalAlignment == VerticalAlignment.TOP) {
                Alignment.TopEnd
            } else {
                Alignment.BottomEnd
            }
        }
        horizontalAlignment == HorizontalAlignment.LEFT -> {
            if (verticalAlignment == VerticalAlignment.TOP) {
                Alignment.TopStart
            } else {
                Alignment.BottomStart
            }
        }
        else -> return
    }

    val dismissState = rememberDismissState()
    val bottomNavHeight = with(LocalDensity.current) { 66.dp.toPx() }.roundToInt()
    BoxWithConstraints(
        modifier = Modifier
    ) {
        if (
            dismissState.isDismissed(DismissDirection.EndToStart)
            || dismissState.isDismissed(DismissDirection.StartToEnd)
        ) {
            buffsViewModel.closeBuff(true)
            LaunchedEffect(Unit) {
                dismissState.reset()
            }
        }
        val anchors = mutableMapOf(
            0f to DismissValue.Default,
        )
        when (containerAlignment) {
            Alignment.TopEnd,
            Alignment.CenterEnd,
            Alignment.BottomEnd -> {
                anchors[constraints.maxWidth.toFloat()] = DismissValue.DismissedToEnd
            }
            Alignment.TopStart,
            Alignment.CenterStart,
            Alignment.BottomStart -> {
                anchors[-constraints.maxWidth.toFloat()] = DismissValue.DismissedToStart
            }
            else -> {
                anchors[constraints.maxWidth.toFloat()] = DismissValue.DismissedToEnd
                anchors[-constraints.maxWidth.toFloat()] = DismissValue.DismissedToStart
            }
        }
        val thresholds = { _: DismissValue, _: DismissValue ->
            FractionalThreshold(0.5f)
        }
        val content = @Composable {
            BuffCompose(
                viewModel = buffsViewModel,
                leaderBoardViewModel = leaderBoardViewModel,
                settingsViewModel = settingsViewModel,
                authViewModel = authViewModel,
                streamViewModel = streamViewModel,
                buffsHorizontalAlignmentState = buffsHorizontalAlignmentState,
                shareIsVisibleState = shareIsVisibleState,
                onSignInClicked = onSignInClicked,
                onEmailEditRequested = onEmailEditRequested,
                onFriendsPageRequested = onFriendsPageRequested,
                onLanguagesPageRequested = onLanguagesPageRequested,
                dismissState = dismissState,
                anchors = anchors,
                thresholds = thresholds,
                onShareClicked = onShareClicked,
                onScreenshotCaptured = onScreenshotCaptured
            )
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(dismissState.offset.value.roundToInt(), 0) }
        ) {
            Layout(
                content = content,
                measurePolicy = MeasurePolicy { measurables, constraints ->
                    if (measurables.isEmpty()) {
                        layout(0, 0) {}
                    } else {
                        val placeables = measurables.map { measurable ->
                            // Measure each child
                            measurable.measure(constraints)
                        }
                        val maxWidth = constraints.maxWidth
                        val maxHeight = constraints.maxHeight

                        val placeable = placeables[0]
                        layout(maxWidth, maxHeight) {
                            val contentWidth = placeable.width
                            val contentHeight = placeable.height
                            placeable.placeRelative(
                                x = calculateXPosition(horizontalAlignment, buffsMargins.horizontalOffset, contentWidth, maxWidth, isInPortraitMode),
                                y = calculateYPosition(verticalAlignment, buffsMargins.verticalOffset, contentHeight, maxHeight, isSecondScreen, bottomNavHeight)
                            )
                        }
                    }
                }
            )
        }
    }
}

private fun calculateYPosition(
    verticalAlignment: VerticalAlignment,
    offset: Float,
    contentHeight: Int,
    maxHeight: Int,
    isSecondScreen: Boolean,
    bottomNavHeight: Int
): Int {
    if (maxHeight == 0 || contentHeight >= maxHeight) {
        return 0
    }
    val percentage = offset.div(100F)
    val y = if (isSecondScreen) {
        maxHeight - contentHeight - bottomNavHeight
    } else if (verticalAlignment == VerticalAlignment.BOTTOM) {
        (maxHeight * (1F - percentage) - contentHeight).roundToInt()
    } else {
        (maxHeight * percentage).roundToInt()
    }
    return y.coerceIn(0, maxHeight - contentHeight)
}

private fun calculateXPosition(
    horizontalAlignment: HorizontalAlignment,
    offset: Float,
    contentWidth: Int,
    maxWidth: Int,
    isPortraitMode: Boolean
): Int {
    if (maxWidth == 0 || contentWidth >= maxWidth) {
        return 0
    }
    val percentage = offset.div(100F)
    val x = if (isPortraitMode) {
        (maxWidth - contentWidth) / 2
    } else if (horizontalAlignment == HorizontalAlignment.RIGHT) {
        (maxWidth * (1F - percentage) - contentWidth).roundToInt()
    } else {
        (maxWidth * percentage).roundToInt()
    }
    return x.coerceIn(0, maxWidth - contentWidth)
}