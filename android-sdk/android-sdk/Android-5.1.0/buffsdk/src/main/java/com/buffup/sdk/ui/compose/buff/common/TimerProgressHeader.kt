package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.animation.core.Transition
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Dimens
import com.buffup.sdk.ui.theme.TextUnits

@Composable
internal fun TimerProgressHeader(
    modifier: Modifier = Modifier,
    properties: TimerProgressHeaderProperties,
    countdownTimer: Pair<Int, Int>,
    showWarningAllowed: Boolean,
    totalTimeProgress: Int,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
) {
    val minHeight = properties.containerMinHeight
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showTimerProgress) {
            TimerProgress(
                modifier = Modifier.weight(1F),
                countdownTimer = countdownTimer,
                totalTimeProgress = totalTimeProgress,
                showWarningAllowed = showWarningAllowed,
                timerTextSize = properties.timerTextSize,
                timerTextLineHeight = properties.timerTextLineHeight,
                height = properties.progressHeight,
                marginBetweenComponents = properties.marginBetweenComponents
            )
        } else {
            Spacer(
                modifier = Modifier
                    .weight(weight = 1F)
                    .height(minHeight),
            )
        }
        if (showCloseButton && BuffSdk.isTvMode.not()) {
            Box(
                modifier = Modifier
                    .height(properties.closeButtonHeight)
                    .width(properties.closeButtonHeight + properties.marginBetweenComponents),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    modifier = Modifier.size(properties.closeButtonHeight),
                    painter = painterResource(R.drawable.sportbuff_ic_icon_close_small),
                    tint = BuffTheme.colors.buff.default.text,
                    contentDescription = "Close Buff Button"
                )
            }
        } else {
            Spacer(
                modifier = Modifier
                    .width(properties.marginBetweenComponents)
                    .height(minHeight),
            )
        }
    }
}

internal class TimerProgressHeaderProperties(
    val containerMinHeight: Dp,
    val progressHeight: Dp,
    val marginBetweenComponents: Dp,
    val closeButtonHeight: Dp,
    val timerTextSize: TextUnit,
    val timerTextLineHeight: TextUnit
)

@Composable
internal fun generateExpandableTimerProgressHeaderProperties(
    collapsedProperties: TimerProgressHeaderProperties,
    expandedProperties: TimerProgressHeaderProperties,
    transition: Transition<Boolean>
): TimerProgressHeaderProperties {
    val containerMinHeight by transition.animateExpandedDp(
        label = "containerMinHeight",
        collapsedValue = collapsedProperties.containerMinHeight,
        expandedValue = expandedProperties.containerMinHeight
    )
    val progressHeight by transition.animateExpandedDp(
        label = "progressHeight",
        collapsedValue = collapsedProperties.progressHeight,
        expandedValue = expandedProperties.progressHeight
    )
    val closeButtonHeight by transition.animateExpandedDp(
        label = "closeButtonHeight",
        collapsedValue = collapsedProperties.closeButtonHeight,
        expandedValue = expandedProperties.closeButtonHeight
    )
    val marginBetweenComponents by transition.animateExpandedDp(
        label = "marginBetweenComponents",
        collapsedValue = collapsedProperties.marginBetweenComponents,
        expandedValue = expandedProperties.marginBetweenComponents
    )
    val timerTextSize by transition.animateExpandedTextUnit(
        label = "timerTextSize",
        collapsedValue = collapsedProperties.timerTextSize,
        expandedValue = expandedProperties.timerTextSize
    )
    val timerTextLineHeight by transition.animateExpandedTextUnit(
        label = "timerTextLineHeight",
        collapsedValue = collapsedProperties.timerTextLineHeight,
        expandedValue = expandedProperties.timerTextLineHeight
    )
    return TimerProgressHeaderProperties(
        containerMinHeight = containerMinHeight,
        progressHeight = progressHeight,
        marginBetweenComponents = marginBetweenComponents,
        closeButtonHeight = closeButtonHeight,
        timerTextSize = timerTextSize.sp,
        timerTextLineHeight = timerTextLineHeight.sp
    )
}

@Suppress("RememberReturnType")
@Composable
internal fun generateTimerProgressHeaderProperties(
    dimens: Dimens,
    textUnits: TextUnits
): TimerProgressHeaderProperties {
    val timerDimens = dimens.timerDimens
    val timerTextUnits = textUnits.timerTextUnits
    return TimerProgressHeaderProperties(
        containerMinHeight = timerDimens.containerMinHeight,
        progressHeight = timerDimens.progressHeight,
        marginBetweenComponents = timerDimens.marginBetweenComponents,
        closeButtonHeight = timerDimens.closeButtonHeight,
        timerTextSize = timerTextUnits.timerTextSize,
        timerTextLineHeight = timerTextUnits.timerTextLinerHeight
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NormalPreview() {
    ThemeWrapper {
        TimerProgressHeader(
            countdownTimer = 12 to 20,
            totalTimeProgress = 15,
            showTimerProgress = true,
            showCloseButton = true,
            showWarningAllowed = true,
            properties = generateTimerProgressHeaderProperties(
                dimens = BuffTheme.dimens,
                textUnits = BuffTheme.textUnits
            )
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WarningPreview() {
    ThemeWrapper {
        TimerProgressHeader(
            countdownTimer = 3 to 80,
            totalTimeProgress = 15,
            showTimerProgress = true,
            showCloseButton = true,
            showWarningAllowed = true,
            properties = generateTimerProgressHeaderProperties(
                dimens = BuffTheme.dimens,
                textUnits = BuffTheme.textUnits
            )
        )
    }
}
