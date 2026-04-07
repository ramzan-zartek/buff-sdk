package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.component.ActionButton
import com.buffup.sdk.ui.component.ConfirmationMeta
import com.buffup.sdk.ui.component.Destination
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.gesturesDisabled
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.compose.topContainer.LeafScreen
import com.buffup.sdk.ui.compose.topContainer.login.SignInBannerFlex
import com.buffup.sdk.ui.group.GroupUiState
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import org.koin.core.component.KoinComponent
import timber.log.Timber

@Composable
internal fun Friends(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    onJoinClicked: () -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
    showLeaderboard: (String, String?) -> Unit
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    val streamViewModel = remember { component.getStreamScoped<StreamViewModel>(streamId) }
    val authViewModel = remember { component.getStreamScoped<AuthViewModel>(streamId) }
    LaunchedEffect(groupViewModel) {
        groupViewModel.getGroups()
    }
    FriendsScreen(
        navController,
        groupViewModel,
        streamViewModel,
        authViewModel,
        onJoinClicked = {
            groupViewModel.resetJoinState()
            onJoinClicked.invoke()
        },
        showConfirmation,
        showLeaderboard,
    )
}

@Composable
internal fun FriendsScreen(
    navController: NavController,
    groupViewModel: GroupViewModel,
    streamViewModel: StreamViewModel,
    authViewModel: AuthViewModel,
    onJoinClicked: () -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
    showLeaderboard: (String, String?) -> Unit
) {
    val uiState by groupViewModel.groupUiState.collectAsState()

    Timber.v("Friends: ${uiState.group}")

    if (uiState.isPartOfGroup()) {
        NavigateToLeaderBoard(
            uiState,
            showLeaderboard,
            unlockGroup = { id ->
                groupViewModel.switchGroupLockState(id, setLock = false)
            }
        )
    }

    val context = LocalContext.current
    CheckGroupState(
        groupState = uiState,
        streamViewModel = streamViewModel,
        authViewModel = authViewModel,
        createGroup = {
            groupViewModel.createFriendsGroup()
        },
        refreshCode = {
            val groupId = groupViewModel.groupUiState.value.group.id
            showConfirmation.invoke(
                groupId,
                ConfirmationMeta.getRefreshInviteCodeConfirmation(context = context),
            )
        },
        onJoinClicked = onJoinClicked,
        onSignInClicked = {
            navController.navigate(LeafScreen.CentralSignIn.createRoute())
        },
        showConfirmation = showConfirmation,
    )

    CheckBackNavigationState(navController, deleteGroup = {
        groupViewModel.deleteGroup()
    })
}

@Composable
internal fun NavigateToLeaderBoard(
    state: GroupUiState,
    showLeaderboard: (String, String?) -> Unit,
    unlockGroup: (id: String) -> Unit,
) {
    val currentState by rememberUpdatedState(newValue = state)

    LaunchedEffect(currentState) {
        val group = state.group
        if (group.id.isNotEmpty()) {
            if (group.membersCount < 2) {
                if (group.isLocked) {
                    unlockGroup(group.id)
                }
            } else {
                showLeaderboard.invoke(group.id, group.channelId)
            }
        }
    }
}

@Composable
internal fun CheckBackNavigationState(
    navController: NavController,
    deleteGroup: () -> Unit,
) {
    val confirmationState =
        navController.currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>(ConfirmationMeta.key)
            ?.observeAsState()

    if (confirmationState?.value == true) {
        deleteGroup.invoke()
    }
}

@Composable
internal fun CheckGroupState(
    groupState: GroupUiState,
    streamViewModel: StreamViewModel,
    authViewModel: AuthViewModel,
    createGroup: () -> Unit,
    refreshCode: () -> Unit,
    onJoinClicked: () -> Unit,
    onSignInClicked: () -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
) {
    val context = LocalContext.current

    FriendsDefaultScreen(
        uiState = groupState,
        streamViewModel = streamViewModel,
        authViewModel = authViewModel,
        createGroup = createGroup,
        refreshCode = refreshCode,
        onJoinClicked = {
            if (groupState.isPartOfGroup().not()) {
                onJoinClicked.invoke()
            } else {
                showConfirmation.invoke(
                    groupState.group.id,
                    if (groupState.group.isOwner) {
                        ConfirmationMeta.getDeleteGroupConfirmation(context, Destination.JOIN_GROUP)
                    } else ConfirmationMeta.getLeaveGroupConfirmation(context)
                )
            }
        },
        onSignInClicked = onSignInClicked
    )
}

@Composable
internal fun FriendsDefaultScreen(
    uiState: GroupUiState,
    streamViewModel: StreamViewModel,
    authViewModel: AuthViewModel,
    createGroup: () -> Unit,
    refreshCode: () -> Unit,
    onJoinClicked: () -> Unit,
    onSignInClicked: () -> Unit,
) {
    val signInBannerVisible by authViewModel.signInBannerVisible
    val signUpConfig by streamViewModel.signUpConfig.observeAsState()
    val signUpMessages = signUpConfig?.signUpMessages

    GradientCard(modifier = Modifier.fillMaxSize(), shape = TopStartRoundedCornerShape()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, top = 0.dp, end = 12.dp, bottom = 12.dp)
                .gesturesDisabled(disabled = signInBannerVisible),
        ) {
            FriendsScreenHeader(onJoinClicked = onJoinClicked)
            FriendsScreenDescription(Modifier.padding(top = 6.dp))
            FriendsScreenCode(
                uiState = uiState,
                modifier = Modifier.padding(top = 6.dp),
                createGroup = createGroup,
                refreshCode = refreshCode,
            )
            FriendsScreenWaitingText(
                uiState,
                Modifier
                    .padding(2.dp)
                    .fillMaxWidth()
            )
        }
        if (signInBannerVisible) {
            SignInBannerFlex(
                modifier = Modifier.fillMaxWidth(),
                blurBackground = true,
                onSignInClicked = onSignInClicked,
                signUpMessage = signUpMessages?.get()?.friendsTab
            )
        }
    }
}

@Composable
internal fun FriendsScreenWaitingText(
    uiState: GroupUiState,
    modifier: Modifier = Modifier,
) {
    if (uiState.isPartOfGroup()) {
        Text(
            text = dynamicStringResource(id = R.string.friends_waitingFriendsToJoin),
            style = BuffTheme.typography.sdk.caption.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
            ),
            modifier = modifier,
        )
    }
}

@Composable
internal fun FriendsScreenHeader(
    onJoinClicked: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = dynamicStringResource(id = R.string.friends_playWithFriends),
            style = BuffTheme.typography.sdk.heading.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 14.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 20.sp,
                textAlign = TextAlign.Start,
            ),
        )

        ActionButton(
            text = dynamicStringResource(id = R.string.friends_joinGroup),
            modifier = Modifier.padding(start = 8.dp),
            colors = BuffButtonDefaults.secondaryButtonColors(),
            textStyle = BuffButtonDefaults.secondaryTextStyle().copy(
                fontSize = 12.sp,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 16.sp
            ),
            onClick = {
                onJoinClicked.invoke()
            }
        )
    }
}

@Composable
internal fun FriendsScreenDescription(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        FriendsScreenDescriptionItem(dynamicStringResource(id = R.string.friends_bulletList1))
        FriendsScreenDescriptionItem(dynamicStringResource(id = R.string.friends_bulletList2))
        FriendsScreenDescriptionItem(dynamicStringResource(id = R.string.friends_bulletList3))
    }
}

@Composable
internal fun FriendsScreenDescriptionItem(title: String) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Image(
                modifier = Modifier.size(20.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_tick_background),
                contentDescription = title,
                colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.accent.default.background),
            )
            Image(
                modifier = Modifier.padding(end = 2.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_tick1),
                contentDescription = title
            )
        }

        Text(
            text = title,
            style = BuffTheme.typography.sdk.caption.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 18.sp,
                textAlign = TextAlign.Start,
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
internal fun FriendsScreenCode(
    uiState: GroupUiState,
    modifier: Modifier = Modifier,
    createGroup: () -> Unit,
    refreshCode: () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        backgroundColor = BuffTheme.colors.floatingPanel.friends.background,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            val isPartOfGroup = uiState.isPartOfGroup()
            Text(
                text = dynamicStringResource(
                    id = if (isPartOfGroup) R.string.friends_inviteCode
                    else R.string.friends_inviteFriends,
                ),
                style = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Start,
                ),
            )

            when (isPartOfGroup) {
                true -> {
                    GroupCodeView(
                        group = uiState.group
                    ) {
                        refreshCode.invoke()
                    }
                }
                false -> {
                    ActionButton(
                        text = dynamicStringResource(id = R.string.friends_createGroup),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = BuffButtonDefaults.primaryButtonTextStyle().copy(
                            fontSize = 14.sp,
                            letterSpacing = TextUnit.Unspecified,
                            lineHeight = 20.sp
                        ),
                    ) {
                        createGroup.invoke()
                    }
                }
            }
        }
    }
}
