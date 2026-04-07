package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavController
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.common.extensions.withoutSpace
import com.buffup.sdk.ui.component.*
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.group.JoinGroupUiScreenState
import com.buffup.sdk.ui.group.JoinGroupUiState
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import org.koin.core.component.KoinComponent

@Composable
internal fun JoinGroup(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    onBackPressed: () -> Unit,
    showConfirmation: (ConfirmationMeta) -> Unit,
    showLeaderboard: (String, String?) -> Unit,
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val joinFlowLifecycleAware = remember(groupViewModel.joinGroupUiState, lifecycleOwner) {
        groupViewModel.joinGroupUiState.flowWithLifecycle(
            lifecycleOwner.lifecycle,
            Lifecycle.State.STARTED
        )
    }

    val state by joinFlowLifecycleAware.collectAsState(JoinGroupUiScreenState())

    JoinGroupScreen(
        uiState = state,
        onBackPressed = onBackPressed,
        onVerify = { code ->
            groupViewModel.verifyCode(code.uppercase()) { state ->
                showLeaderboard(state.group.id, state.group.channelId)
            }
        },
        onJoinGroup = { _, code ->
        },
        onCodeChange = {
            groupViewModel.onCodeChange(it.uppercase())
        }
    )

    CheckStateSideEffects(state) {
        showConfirmation.invoke(it)
        groupViewModel.resetJoinState()
    }
}

@Composable
internal fun CheckStateSideEffects(
    joinGroupUiState: JoinGroupUiScreenState,
    showConfirmation: (ConfirmationMeta) -> Unit,
) {
    val currentState by rememberUpdatedState(newValue = joinGroupUiState)
    val context = LocalContext.current

    LaunchedEffect(currentState) {
        when (val state = currentState.joinState) {
            is JoinGroupUiState.GroupJoinError -> {
                val meta = ConfirmationMeta.createEmptyConfirmation().copy(
                    title = context.getDynamicString(R.string.friends_unableToJoinGroup),
                    subTitle = state.error,
                    description = context.getDynamicString(R.string.general_tryAgain),
                    neutralButtonText = context.getDynamicString(R.string.general_okay),
                    negativeButtonText = "",
                    iconType = IconType.TRIANGLE,
                    destination = Destination.JOIN_GROUP
                )
                showConfirmation.invoke(meta)
            }
            is JoinGroupUiState.GroupIsLockedError -> {
                val meta = ConfirmationMeta.createEmptyConfirmation().copy(
                    title = context.getDynamicString(R.string.friends_unableToJoinGroup),
                    subTitle = context.getDynamicString(R.string.friends_groupIsLocked),
                    description = context.getDynamicString(R.string.general_tryAgain),
                    neutralButtonText = context.getDynamicString(R.string.general_okay),
                    negativeButtonText = "",
                    iconType = IconType.TRIANGLE,
                    destination = Destination.JOIN_GROUP
                )
                showConfirmation.invoke(meta)
            }
            else -> {}
        }
    }
}

@Preview
@Composable
fun JoinGroupScreenPreview() {
    JoinGroupScreen(
        uiState = JoinGroupUiScreenState(joinState = JoinGroupUiState.Default),
        onBackPressed = {}, onJoinGroup = { _, _ -> },
        onVerify = {}, onCodeChange = {}
    )
}

@Composable
internal fun JoinGroupScreen(
    uiState: JoinGroupUiScreenState,
    onBackPressed: () -> Unit,
    onJoinGroup: (groupId: String, code: String) -> Unit,
    onVerify: (String) -> Unit,
    onCodeChange: (String) -> Unit,
) {

    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = TopStartRoundedCornerShape(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AlignedTitleTopBar(
                title = dynamicStringResource(id = R.string.friends_joinFriendsTitle),
                titleTextAlign = TextAlign.Center,
                onBackPressed = onBackPressed,
            )
            Text(
                text = dynamicStringResource(id = R.string.friends_joinFriendsInviteCode),
                modifier = Modifier.padding(all = 16.dp),
                style = BuffTheme.typography.sdk.caption.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Start,
                ),
            )

            JoinGroupCodeScreen(
                uiState = uiState,
                onJoinGroup = onJoinGroup,
                onVerify = onVerify,
                onCodeChange = onCodeChange
            )
        }
    }
}

@Composable
internal fun JoinGroupCodeScreen(
    uiState: JoinGroupUiScreenState,
    modifier: Modifier = Modifier,
    onJoinGroup: (groupId: String, code: String) -> Unit,
    onVerify: (String) -> Unit,
    onCodeChange: (String) -> Unit,
) {
    var invitedCode by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
                style = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.friends.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Start,
                ),
            )

            val borderColor = when (uiState.joinState) {
                is JoinGroupUiState.CodeVerificationError -> BuffTheme.colors.floatingPanel.semantic.error
                is JoinGroupUiState.Verified -> BuffTheme.colors.floatingPanel.semantic.success
                else -> BuffTheme.colors.floatingPanel.accent.default.background
            }
            SimpleTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(0.dp)
                    .align(Alignment.CenterHorizontally),
                value = invitedCode,
                onChange = {
                    if (it.length < 15) {
                        invitedCode = it.uppercase()
                        onCodeChange.invoke(it.uppercase())
                    }
                },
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
                    Box(
                        modifier = Modifier.padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        innerTextField()
                    }
                },
                borderColor = borderColor,
                readOnly = false,
                visualTransformation = getGroupCodeTransformation(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
            )

            JoinGroupFooter(
                uiState,
                onReset = {
                    invitedCode = ""
                    onCodeChange.invoke("")
                }, onJoinGroup = { id ->
                    onJoinGroup.invoke(id, invitedCode.withoutSpace())
                },
                onVerify = {
                    onVerify.invoke(invitedCode.withoutSpace())
                }
            )
        }
    }
}

internal data class GroupFooterFeedback(
    @DrawableRes val messageIcon: Int? = null,
    val messageIconColor: Color? = null,
    val message: String = "",
    val messageTextColor: Color? = null,
    val actionButtonText: String,
    val actionButtonTextColor: Color? = null,
    val actionButtonBackgroundColor: Color? = null,
)

@Composable
internal fun JoinGroupFooter(
    uiState: JoinGroupUiScreenState,
    onReset: () -> Unit,
    onJoinGroup: (String) -> Unit,
    onVerify: () -> Unit,
) {
    val buttonStates =
        if (uiState.inProgress) ActionButtonStates.LOADING else ActionButtonStates.SUCCESS

    val joinUIState = uiState.joinState
    val footer = when (joinUIState) {
        JoinGroupUiState.CodeVerificationError -> GroupFooterFeedback(
            messageIcon = R.drawable.sportbuff_ic_cross_small,
            messageIconColor = BuffTheme.colors.floatingPanel.semantic.error,
            message = dynamicStringResource(id = R.string.friends_codeValidationFailed),
            messageTextColor = BuffTheme.colors.floatingPanel.default.text,
            actionButtonText = dynamicStringResource(id = R.string.general_reset),
            actionButtonTextColor = BuffTheme.colors.shades.white,
            actionButtonBackgroundColor = BuffTheme.colors.floatingPanel.semantic.error,
        )
        is JoinGroupUiState.Verified -> GroupFooterFeedback(
            messageIcon = R.drawable.sportbuff_ic_tick_small,
            messageIconColor = BuffTheme.colors.floatingPanel.semantic.success,
            message = dynamicStringResource(
                id = R.string.friends_myGroupName,
                joinUIState.information.name
            ),
            messageTextColor = BuffTheme.colors.floatingPanel.default.text,
            actionButtonText = dynamicStringResource(id = R.string.friends_joinGroup),
            actionButtonTextColor = BuffTheme.colors.shades.white,
            actionButtonBackgroundColor = BuffTheme.colors.floatingPanel.semantic.success,
        )
        else -> GroupFooterFeedback(
            actionButtonText = dynamicStringResource(id = R.string.friends_joinGroup),
            actionButtonTextColor = BuffTheme.colors.button.primary.text,
            actionButtonBackgroundColor = BuffTheme.colors.button.primary.background,
        )
    }

    val alpha = if (uiState.joinState is JoinGroupUiState.Default) 0.4F else 1F

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (footer.messageIcon != null) {
                Image(
                    modifier = Modifier.size(9.dp),
                    painter = painterResource(id = footer.messageIcon),
                    contentDescription = footer.message,
                    colorFilter = footer.messageIconColor?.let { ColorFilter.tint(it) },
                )
            }
            Text(
                modifier = Modifier.widthIn(max = 180.dp),
                text = footer.message,
                style = BuffTheme.typography.sdk.body.copy(
                    color = footer.messageTextColor ?: BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Start,
                ),
            )
        }

        val isJoinUIStateVerified = joinUIState is JoinGroupUiState.Verified
        ActionButton(
            text = footer.actionButtonText,
            textStyle = BuffButtonDefaults.primaryButtonTextStyle(
                enabled = !isJoinUIStateVerified
            ).copy(
                fontSize = 14.sp,
                letterSpacing = TextUnit.Unspecified,
                lineHeight = 20.sp,
            ),
            modifier = Modifier
                .widthIn(min = 92.dp)
                .alpha(alpha),
            enabled = !isJoinUIStateVerified,
            state = buttonStates,
        ) {
            when (val state = uiState.joinState) {
                JoinGroupUiState.CodeVerificationError -> {
                    onReset.invoke()
                }
                is JoinGroupUiState.Verified -> {
                    onJoinGroup.invoke(state.information.id)
                }
                JoinGroupUiState.ReadyToBeVerified -> {
                    onVerify.invoke()
                }
                else -> {}
            }
        }
    }
}
