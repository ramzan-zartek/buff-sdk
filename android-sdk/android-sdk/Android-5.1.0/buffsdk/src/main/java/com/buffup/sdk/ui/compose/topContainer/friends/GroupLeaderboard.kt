package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.component.ImageWithBackground
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.topContainer.leaderboard.LeaderboardRankings
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.group.LeaderboardUiState
import com.buffup.sdk.ui.theme.BuffTheme
import org.koin.core.component.KoinComponent

@Composable
internal fun GroupLeaderboard(
    streamId: String,
    groupId: String,
    channelID: String,
    component: KoinComponent,
    profileIsEnabled: Boolean,
    chatIsEnabled: Boolean,
    openProfile: (userId: String, leaderBoardId: String) -> Unit,
    editProfile: () -> Unit,
    openSettings: (groupID: String) -> Unit,
    openChat: (groupID: String, channelID: String) -> Unit,
    groupRemoved: () -> Unit,
    kickUser: ((user: StandingUser) -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    LaunchedEffect(groupViewModel) {
        groupViewModel.getDate(groupId)
        groupViewModel.getUnReadCount(channelID)
    }
    val uiState = groupViewModel.leaderboardUiStateState.collectAsState()
    val groupUiState = groupViewModel.groupUiState.collectAsState()
    GroupLeaderboardContainer(
        uiState = uiState.value,
        profileIsEnabled = profileIsEnabled,
        chatIsEnabled = chatIsEnabled,
        openProfile = openProfile,
        editProfile = editProfile,
        openSettings = openSettings,
        openChat = openChat,
        groupRemoved = groupRemoved,
        kickUser = kickUser,
        newMessage = groupUiState.value.newMessage,
        onShareClicked = onShareClicked
    )
}

@Preview
@Composable
internal fun GroupLeaderboardPreview() {
    GroupLeaderboardContainer(
        uiState = LeaderboardUiState(
            standingUsers = listOf(StandingUser.empty)
        ),
        profileIsEnabled = true,
        chatIsEnabled = true,
        openProfile = { _, _ -> },
        editProfile = {},
        openSettings = {},
        openChat = { _, _ -> },
        groupRemoved = {}
    )
}

@Composable
internal fun GroupLeaderboardContainer(
    uiState: LeaderboardUiState,
    profileIsEnabled: Boolean,
    chatIsEnabled: Boolean,
    openProfile: (userId: String, leaderBoardId: String) -> Unit,
    editProfile: () -> Unit,
    openSettings: (groupID: String) -> Unit,
    openChat: (groupID: String, channelID: String) -> Unit,
    groupRemoved: () -> Unit,
    kickUser: ((user: StandingUser) -> Unit)? = null,
    newMessage: Boolean = false,
    onShareClicked: (() -> Unit)? = null
) {

    NavigateToGroupHome(uiState, groupRemoved)

    GradientCard(modifier = Modifier.fillMaxSize(), shape = TopStartRoundedCornerShape()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GroupLeaderboardHeader(uiState, chatIsEnabled, openSettings, openChat, newMessage)
            GroupLeaderboardStanding(
                uiState = uiState,
                profileIsEnabled = profileIsEnabled,
                openProfile = openProfile,
                editProfile = editProfile,
                modifier = Modifier.weight(1F),
                kickUser = kickUser,
                onShareClicked = onShareClicked
            )
        }
    }
}

@Composable
internal fun NavigateToGroupHome(
    state: LeaderboardUiState,
    groupRemoved: () -> Unit,
) {
    val currentState by rememberUpdatedState(newValue = state)

    LaunchedEffect(currentState) {
        if (state.group.isRemoved) {
            groupRemoved.invoke()
        }
    }
}

@Composable
internal fun GroupLeaderboardStanding(
    uiState: LeaderboardUiState,
    profileIsEnabled: Boolean,
    openProfile: (userId: String, leaderBoardId: String) -> Unit,
    editProfile: () -> Unit,
    modifier: Modifier,
    kickUser: ((user: StandingUser) -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    val list = uiState.standingUsers
    LeaderboardRankings(
        modifier = modifier,
        content = list,
        isLoading = false,
        isEditActionsEnabled = uiState.group.isOwner,
        profileIsEnabled = profileIsEnabled,
        openProfile = { user ->
            if (user.currentUser) {
                editProfile.invoke()
            } else {
                openProfile.invoke(user.id, user.leaderboardId)
            }
        },
        kickUser = { user ->
            if (uiState.group.isOwner) {
                kickUser?.invoke(user)
            }
        },
        onShareClicked = onShareClicked
    )
}

@Composable
internal fun GroupLeaderboardHeader(
    uiState: LeaderboardUiState,
    chatIsEnabled: Boolean,
    openSettings: (groupID: String) -> Unit,
    openChat: (groupID: String, channelID: String) -> Unit,
    newMessage: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 30.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Text(
            text = dynamicStringResource(
                id = R.string.friends_myGroupName,
                uiState.group.membersCount
            ),
            style = BuffTheme.typography.sdk.title.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 20.sp,
                textAlign = TextAlign.Start,
            ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            if (chatIsEnabled) {
                ImageWithBackground(
                    image = painterResource(id = R.drawable.sportbuff_ic_chat),
                    backgroundColor = BuffTheme.colors.button.secondary.background,
                    imageTint = ColorFilter.tint(BuffTheme.colors.button.secondary.text),
                    contentDescription = dynamicStringResource(id = R.string.friends_chat),
                    modifier = Modifier.size(32.dp),
                    showDot = newMessage
                ) {
                    uiState.group.let { openChat.invoke(it.id, it.channelId ?: "") }
                }
            }
            ImageWithBackground(
                image = painterResource(id = R.drawable.sportbuff_ic_tab_settings),
                backgroundColor = BuffTheme.colors.button.secondary.background,
                imageTint = ColorFilter.tint(BuffTheme.colors.button.secondary.text),
                contentDescription = dynamicStringResource(id = R.string.general_settings),
                modifier = Modifier.size(32.dp)
            ) {
                openSettings.invoke(uiState.group.id)
            }
        }
    }
}
