package com.buffup.sdk.ui.compose.decor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.ui.compose.snooze.SnoozeBubble
import com.buffup.sdk.ui.notifications.NotificationsViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
internal fun BoxScope.Snooze(
    notificationsViewModel: NotificationsViewModel,
    contentHorizontalAlignmentState: State<HorizontalAlignment>,
    decorMarginsState: State<PercentageMargins>,
) {
    val decorMargins by decorMarginsState
    val contentVisibility by contentHorizontalAlignmentState
    val containerAlignment: Alignment
    val horizontalAlignment: Alignment.Horizontal
    val padding: DpMargins = decorMargins.dp(
        horizontalAlignment = contentVisibility,
        verticalAlignment = VerticalAlignment.TOP,
    )
    val revealAnimationPivotFractionX: Float
    when (contentVisibility) {
        HorizontalAlignment.RIGHT -> {
            containerAlignment = Alignment.TopEnd
            horizontalAlignment = Alignment.End
            revealAnimationPivotFractionX = 1F
        }
        HorizontalAlignment.LEFT -> {
            containerAlignment = Alignment.TopStart
            horizontalAlignment = Alignment.Start
            revealAnimationPivotFractionX = 0F
        }
        HorizontalAlignment.UNSPECIFIED -> return
    }
    Column(
        modifier = Modifier
            .align(containerAlignment)
            .padding(
                start = padding.start,
                top = padding.top,
                end = padding.end,
                bottom = padding.bottom,
            ),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = horizontalAlignment,
    ) {
        val snoozeVisible by remember { mutableStateOf(true) }
        val circularReveal = TransformOrigin(
            pivotFractionX = revealAnimationPivotFractionX,
            pivotFractionY = 0F,
        )
        AnimatedVisibility(
            visible = snoozeVisible,
            enter = scaleIn(transformOrigin = circularReveal),
            exit = scaleOut(transformOrigin = circularReveal),
        ) {
            SnoozeBubble(
                viewModel = notificationsViewModel,
            )
        }
    }
}