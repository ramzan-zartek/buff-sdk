package com.buffup.sdk.ui.compose.snooze

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.notifications.NotificationsState
import com.buffup.sdk.ui.notifications.NotificationsViewModel
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun SnoozeBubble(
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel,
) {
    val notificationsUIState by viewModel.notificationsState.observeAsState(
        initial = NotificationsViewModel.NotificationUiState(NotificationsState.NORMAL, true)
    )
    if (notificationsUIState.notificationsState == NotificationsState.NORMAL) return

    SnoozeBubble(
        modifier = modifier,
    ) { viewModel.resumeBuffs() }
}

@Composable
private fun SnoozeBubble(
    modifier: Modifier = Modifier,
    onSnoozeClick: () -> Unit,
) {
    Column(
        modifier = modifier.then(Modifier.padding(vertical = 3.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        val imageShape = CircleShape
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(imageShape)
                .background(
                    color = BuffTheme.colors.floatingPanel.friends.background,
                    shape = imageShape,
                )
                .clickable { onSnoozeClick() },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 5.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_snooze_buff_notifications),
                contentDescription = dynamicStringResource(id = R.string.settings_snooze),
                colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon),
            )
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun SnoozeBubblePreview() {
    ThemeWrapper {
        SnoozeBubble {}
    }
}
