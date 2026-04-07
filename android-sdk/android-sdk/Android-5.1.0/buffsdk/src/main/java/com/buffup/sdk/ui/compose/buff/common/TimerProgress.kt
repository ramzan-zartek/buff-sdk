package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun TimerProgress(
    modifier: Modifier = Modifier,
    countdownTimer: Pair<Int, Int>,
    totalTimeProgress: Int,
    timerTextSize: TextUnit,
    timerTextLineHeight: TextUnit,
    height: Dp,
    marginBetweenComponents: Dp,
    showWarningAllowed: Boolean = true,
) {
    Row(
        modifier = modifier.padding(0.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val (countdownSeconds, countdownProgress) = countdownTimer

        val progressColor = if (showWarningAllowed) when {
            countdownSeconds <= TIMER_ANIMATION_WARNING_END_TIME -> BuffTheme.colors.timer.end
            countdownSeconds <= TIMER_ANIMATION_WARNING_START_TIME -> BuffTheme.colors.timer.middle
            else -> null
        }
        else null
        Text(
            text = String.format("%02d:%02d", countdownSeconds / 60, countdownSeconds % 60),
            modifier = Modifier.wrapContentSize(),
            style = BuffTheme.typography.buff.caption.copy(
                color = progressColor ?: BuffTheme.colors.buff.default.text,
                fontSize = timerTextSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = timerTextSize.letterSpacingDense(times = 0.02F),
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.width(marginBetweenComponents))
        val progress =
            if (countdownSeconds == totalTimeProgress && countdownSeconds == totalTimeProgress) 1F
            else (100 - countdownProgress) / 100F
        val animatedProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(1000, 0, easing = LinearEasing)
        )
        LinearProgressIndicator(
            modifier = Modifier
                .weight(1F)
                .height(height),
            progress = animatedProgress,
            color = progressColor ?: BuffTheme.colors.timer.start,
            backgroundColor = BuffTheme.colors.timer.background,
        )
    }
}

private const val TIMER_ANIMATION_WARNING_START_TIME = 10
private const val TIMER_ANIMATION_WARNING_END_TIME = 5

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TimerProgressNormalPreview() {
    ThemeWrapper {
        TimerProgress(
            countdownTimer = 12 to 20,
            totalTimeProgress = 15,
            height = 3.dp,
            timerTextSize = 10.sp,
            timerTextLineHeight = 11.sp,
            marginBetweenComponents = 8.dp
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TimerProgressWarningPreview() {
    ThemeWrapper {
        TimerProgress(
            countdownTimer = 3 to 80,
            totalTimeProgress = 15,
            height = 3.dp,
            timerTextSize = 10.sp,
            timerTextLineHeight = 11.sp,
            marginBetweenComponents = 8.dp
        )
    }
}
