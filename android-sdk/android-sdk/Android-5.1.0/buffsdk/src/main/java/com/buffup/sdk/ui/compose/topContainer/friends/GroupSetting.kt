package com.buffup.sdk.ui.compose.topContainer.friends

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.copyToClipboard
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.common.extensions.withoutSpace
import com.buffup.sdk.data.api.models.group.Group
import com.buffup.sdk.ui.component.ActionButton
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.component.ConfirmationMeta
import com.buffup.sdk.ui.component.SimpleTextField
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.group.GroupUiState
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import kotlinx.coroutines.delay
import org.koin.core.component.KoinComponent
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun GroupSetting(
    navController: NavController,
    streamId: String,
    groupId: String,
    component: KoinComponent,
    backPressed: () -> Unit,
    backToHome: () -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    val groupUiState = groupViewModel.groupUiState.collectAsState()
    CheckSettingsBackNavigationConfirmation(navController) {
        if (groupUiState.value.group.isOwner) {
            groupViewModel.deleteGroup()
        } else {
            groupViewModel.leaveGroup()
        }
    }
    NavigateToGroupHomFromSettings(groupUiState.value, backToHome)

    GradientCard(modifier = Modifier.fillMaxSize(), shape = TopStartRoundedCornerShape()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            AlignedTitleTopBar(
                title = dynamicStringResource(id = R.string.friends_groupSettingsTitle),
                titleTextAlign = TextAlign.Center,
                onBackPressed = backPressed,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                val context = LocalContext.current
                GroupSettingsView(
                    group = groupUiState.value.group,
                    onRefresh = {
                        showConfirmation.invoke(
                            groupId,
                            ConfirmationMeta.getRefreshInviteCodeConfirmation(context = context),
                        )
                    },
                    onLock = {
                        groupViewModel.switchGroupLockState()
                    },
                    showConfirmation = showConfirmation,
                )
            }
        }
    }
}

@Composable
internal fun NavigateToGroupHomFromSettings(
    state: GroupUiState,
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
internal fun CheckSettingsBackNavigationConfirmation(
    navController: NavController,
    removeGroup: () -> Unit,
) {
    val confirmationState =
        navController.currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>(ConfirmationMeta.key)
            ?.observeAsState()

    if (confirmationState?.value == true) {
        removeGroup.invoke()
    }
}

@Preview
@Composable
fun TestGroup() {
    Column {
        GroupSettingsView(Group.empty, {}, {}, { _, _ -> run {} })
    }
}

@Composable
internal fun GroupSettingsView(
    group: Group,
    onRefresh: () -> Unit,
    onLock: (lock: Boolean) -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(4.dp),
        backgroundColor = BuffTheme.colors.floatingPanel.friends.background,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
        ) {
            Text(
                text = dynamicStringResource(id = R.string.friends_inviteCode),
                style = BuffTheme.typography.sdk.title.copy(
                    color = BuffTheme.colors.floatingPanel.friends.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Start,
                ),
            )
            GroupCodeView(
                group = group,
                onRefresh = onRefresh
            )
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(4.dp),
        backgroundColor = BuffTheme.colors.floatingPanel.friends.background,
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
        ) {
            Text(
                text = dynamicStringResource(
                    id = R.string.friends_groupMembershipTitle,
                ),
                style = BuffTheme.typography.sdk.title.copy(
                    color = BuffTheme.colors.floatingPanel.friends.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Start,
                ),
            )
            GroupAccessView(
                group = group,
                onLock = onLock,
                showConfirmation = showConfirmation
            )
        }
    }
}

@Composable
internal fun GroupAccessView(
    group: Group,
    onLock: (lock: Boolean) -> Unit,
    showConfirmation: (String, ConfirmationMeta) -> Unit,
) {
    var isGroupLocked by remember { mutableStateOf(group.isLocked) }

    val context = LocalContext.current
    if (group.isOwner) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = dynamicStringResource(
                    id = if (isGroupLocked) {
                        R.string.friends_groupUnlock
                    } else {
                        R.string.friends_groupLock
                    }
                ),
                style = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.friends.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Start,
                ),
            )

            Switch(
                checked = isGroupLocked,
                onCheckedChange = {
                    isGroupLocked = it
                    onLock.invoke(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BuffTheme.colors.shades.white,
                    checkedTrackColor = BuffTheme.colors.floatingPanel.accent.default.background,
                    checkedTrackAlpha = 1F,
                    uncheckedThumbColor = BuffTheme.colors.shades.white,
                    uncheckedTrackColor = BuffTheme.colors.floatingPanel.toggleSwitch,
                    uncheckedTrackAlpha = 1F,
                )
            )
        }
    }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        val meta: ConfirmationMeta
        val actionDescriptionText: String
        val actionButtonText: String
        if (group.isOwner) {
            meta = ConfirmationMeta.getDeleteGroupConfirmationWithFriends(context)
            actionDescriptionText = meta.title
            actionButtonText = meta.negativeButtonText
        } else {
            meta = ConfirmationMeta.getLeaveGroupConfirmation(context)
            actionDescriptionText = context.getDynamicString(R.string.friends_joinAnotherGroup)
            actionButtonText = context.getDynamicString(R.string.friends_leave)
        }

        Text(
            text = actionDescriptionText,
            style = BuffTheme.typography.sdk.body.copy(
                color = BuffTheme.colors.floatingPanel.friends.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 16.sp,
                textAlign = TextAlign.Start,
            ),
        )

        ActionButton(
            text = actionButtonText,
            colors = BuffButtonDefaults.dangerButtonColors(),
            textStyle = BuffButtonDefaults.dangerButtonTextStyle().copy(
                fontSize = 14.sp,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 20.sp
            ),
        ) {
            showConfirmation.invoke(group.id, meta)
        }
    }
}

@Composable
internal fun GroupCodeView(
    group: Group,
    onRefresh: () -> Unit,
) {
    var copiedState by remember { mutableStateOf(false) }
    if (copiedState) {
        LaunchedEffect(Unit) {
            delay(2.seconds)
            copiedState = false
        }
    }
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SimpleTextField(
            modifier = Modifier
                .weight(weight = 1f)
                .heightIn(min = 34.dp),
            value = when {
                group.isLocked -> dynamicStringResource(id = R.string.friends_groupIsLocked)
                copiedState -> dynamicStringResource(id = R.string.general_copied)
                else -> group.inviteCode
            } ?: "",
            readOnly = true,
            backGroundColor = BuffTheme.colors.shades.white,
            textStyle = BuffTheme.typography.sdk.body.copy(
                color = BuffTheme.colors.shades.black,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            ),
            decorationBox = { innerTextField ->
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(weight = 1F)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        innerTextField()
                        if (!group.isLocked) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(all = 4.dp)
                                    .clickable {
                                        copiedState = true
                                        context.copyToClipboard(group.inviteCode.withoutSpace())
                                    },
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.sportbuff_ic_copy),
                                    contentDescription = dynamicStringResource(id = R.string.general_copied),
                                    colorFilter = ColorFilter.tint(BuffTheme.colors.shades.black),
                                )
                            }
                        }
                    }
                }
            },
            visualTransformation = if (group.isLocked or copiedState) VisualTransformation.None
            else getGroupCodeTransformation()
        )
        if (group.isOwner) {
            val isRefreshEnabled = !group.isLocked
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .padding(vertical = 1.dp)
                    .alpha(if (isRefreshEnabled) 1.0F else 0.5F)
                    .background(
                        color = BuffTheme.colors.button.primary.background,
                        shape = RoundedCornerShape(4.dp),
                    )
                    .clickable(enabled = isRefreshEnabled) {
                        onRefresh.invoke()
                        copiedState = false
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(id = R.drawable.sportbuff_ic_icon_filled_reset),
                    contentDescription = "",
                    colorFilter = ColorFilter.tint(BuffTheme.colors.button.primary.text),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .padding(vertical = 1.dp)
                .background(
                    color = BuffTheme.colors.button.primary.background,
                    shape = RoundedCornerShape(4.dp),
                )
                .clickable {
                    shareGroupInvitation(
                        context = context,
                        groupCode = group.inviteCode.toString()
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.size(20.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_share),
                contentDescription = "",
                colorFilter = ColorFilter.tint(BuffTheme.colors.button.primary.text),
            )
        }
    }
}

private fun shareGroupInvitation(context: Context, groupCode: String) {
    val text =
        "Hey! I am playing Sport Buff. Join now and play along! My friend group code is $groupCode"
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }

    context.startActivity(Intent.createChooser(sendIntent, null))
}
