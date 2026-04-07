package com.buffup.sdk.ui.compose.topContainer.leaderboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.LeaderBoardViewStandings
import com.buffup.sdk.common.UriUtils
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.domain.model.LeaderboardEntity
import com.buffup.sdk.domain.model.getBannerContent
import com.buffup.sdk.domain.model.getDisplayTitle
import com.buffup.sdk.domain.model.isVip
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.models.leaderboard.StandingUser.Companion.randomUsersList
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.gifPainter
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.compose.topContainer.leaderboard.LeaderboardConst.LEADERBOARD_ITEM_MIN_HEIGHT
import com.buffup.sdk.ui.compose.topContainer.login.SignInBannerInline
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.leaderboard.LeaderboardSnackBar
import com.buffup.sdk.ui.leaderboard.LeaderboardUIState
import com.buffup.sdk.ui.leaderboard.LeaderboardUiModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import org.koin.core.component.KoinComponent

internal object LeaderboardConst {
    const val ITEMS_TO_DISPLAY = 5
    const val ITEMS_TO_DISPLAY_WITH_SPONSORED_IMAGE = 3
    const val LEADERBOARD_ITEM_MIN_HEIGHT = 36
}

internal enum class HeaderState {
    TOP, BOTTOM, CENTER, HIDE
}

@Composable
internal fun Leaderboard(
    streamId: String,
    component: KoinComponent,
    profileIsEnabled: Boolean,
    openProfile: (leaderboard: LeaderboardEntity, user: StandingUser) -> Unit,
    editProfile: () -> Unit,
    onSignInClicked: () -> Unit,
    onShareClicked: (() -> Unit)? = null
) {
    val leaderBoardViewModel = remember { component.getStreamScoped<LeaderBoardViewModel>(streamId) }
    val streamViewModel = remember { component.getStreamScoped<StreamViewModel>(streamId) }
    val authViewModel = remember { component.getStreamScoped<AuthViewModel>(streamId) }
    LaunchedEffect(Unit) {
        leaderBoardViewModel.getLeaderBoardAndStandings()
    }
    val signUpConfig by streamViewModel.signUpConfig.observeAsState()
    val signUpMessages = signUpConfig?.signUpMessages

    val leaderboardState = leaderBoardViewModel.leaderBoardUIState.observeAsState()

    leaderboardState.value?.let { state ->
        LeaderBoardScreen(
            state = state,
            profileIsEnabled = profileIsEnabled,
            signInBannerVisible = authViewModel.signInBannerVisible.value,
            openProfile = openProfile,
            editProfile = editProfile,
            onSignInClicked = onSignInClicked,
            signUpMessage = signUpMessages?.get()?.leaderboardBanner,
            onShareClicked = onShareClicked
        )
    } ?: run {
        GradientCard(
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
        ) {}
    }
}

@Composable
internal fun LeaderBoardScreen(
    state: LeaderboardUIState,
    profileIsEnabled: Boolean,
    signInBannerVisible: Boolean,
    openProfile: (leaderboard: LeaderboardEntity, user: StandingUser) -> Unit,
    editProfile: () -> Unit,
    onSignInClicked: () -> Unit,
    signUpMessage: String?,
    onShareClicked: (() -> Unit)? = null
) {
    var leaderboardSelection by remember {
        mutableStateOf(state.leaderBoards.map { it.leaderboard }.firstOrNull())
    }
    val backgroundGradient = if (leaderboardSelection?.isVip() == true) {
        BuffTheme.colors.floatingPanel.vip.default.background
    } else {
        BuffTheme.colors.floatingPanel.default.background
    }
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        backgroundGradient = backgroundGradient
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column {
                LeaderboardTabs(
                    tabData = state.leaderBoards.map { it.leaderboard },
                    onTabClick = {
                        leaderboardSelection = it
                    })
                LeaderboardData(
                    modifier = Modifier.weight(1F),
                    leaderBoardViewStandings = state.leaderboardsStandings,
                    selectedLeaderboard = leaderboardSelection,
                    profileIsEnabled = profileIsEnabled,
                    openProfile = openProfile,
                    editProfile = editProfile,
                    onShareClicked = onShareClicked
                )
            }
            if (signInBannerVisible) {
                SignInBannerInline(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onSignInClicked = onSignInClicked,
                    signUpMessage = signUpMessage
                )
            } else {
                state.leaderBoards.find {
                    it.leaderboard.id == leaderboardSelection?.id
                }?.snackBar?.let {
                    LeaderboardSnackBar(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        snackBar = it
                    )
                }
            }
        }
    }
}

@Composable
internal fun LeaderboardSnackBar(
    modifier: Modifier = Modifier,
    snackBar: LeaderboardSnackBar
) {
    Box(
        modifier = modifier.background(
            color = Color(snackBar.backgroundColor),
            shape = RectangleShape,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 6.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (snackBar.iconRes != null) {
                Box(
                    modifier = Modifier
                        .wrapContentHeight()
                        .width(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        modifier = Modifier.wrapContentSize(),
                        painter = painterResource(id = snackBar.iconRes),
                        contentDescription = ""
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                modifier = Modifier
                    .width(0.dp)
                    .weight(1F),
                text = dynamicStringResource(id = snackBar.text),
                style = BuffTheme.typography.sdk.title.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            if (snackBar.bits != null) {
                Spacer(modifier = Modifier.width(20.dp))
                Image(
                    modifier = Modifier
                        .width(9.dp)
                        .height(10.dp),
                    painter = painterResource(id = R.drawable.sportbuff_ic_twitch_bits),
                    contentDescription = ""
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    modifier = Modifier.wrapContentSize(),
                    text = snackBar.bits.toString(),
                    style = BuffTheme.typography.sdk.title.copy(
                        color = BuffTheme.colors.floatingPanel.default.text,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
internal fun LeaderboardTabs(
    tabData: List<LeaderboardEntity>,
    onTabClick: (selectedLeaderboard: LeaderboardEntity) -> Unit
) {
    val scrollState = rememberScrollState()
    val tabSelection = remember { mutableStateOf(0) }
    Row(
        modifier = Modifier
            .padding(top = 8.dp, bottom = 12.dp)
            .height(28.dp)
            .horizontalScroll(scrollState),
    ) {
        tabData.forEachIndexed { index, leaderboard ->
            val isFirst = index == 0
            val isLast = index == tabData.lastIndex
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .fillMaxHeight()
            ) {
                Spacer(modifier = Modifier.width(if (isFirst) 8.dp else 4.dp))
                TabButton(tabSelection, index, tabData, onTabClick, leaderboard)
                Spacer(modifier = Modifier.width(if (isLast) 8.dp else 4.dp))
            }
        }
    }
}

@Composable
private fun TabButton(
    tabSelection: MutableState<Int>,
    index: Int,
    tabData: List<LeaderboardEntity>,
    onTabClick: (selectedLeaderboard: LeaderboardEntity) -> Unit,
    leaderboard: LeaderboardEntity
) {
    val isSelected = tabSelection.value == index
    Button(
        modifier = Modifier
            .wrapContentWidth()
            .fillMaxHeight(),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = if (isSelected) {
                if (leaderboard.isVip()) {
                    BuffTheme.colors.leaderboard.vip.selected.background
                } else {
                    BuffTheme.colors.leaderboard.standard.selected.background
                }
            } else {
                if (leaderboard.isVip()) {
                    BuffTheme.colors.leaderboard.vip.default.background
                } else {
                    BuffTheme.colors.leaderboard.standard.default.background
                }
            }
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        onClick = {
            tabSelection.value = index
            onTabClick(tabData[index])
        },
        elevation = null
    ) {
        Text(
            text = leaderboard.getDisplayTitle() ?: leaderboard.name,
            style = BuffTheme.typography.sdk.title.copy(
                color = if (isSelected) {
                    if (leaderboard.isVip()) {
                        BuffTheme.colors.leaderboard.vip.selected.text
                    } else {
                        BuffTheme.colors.leaderboard.standard.selected.text
                    }
                } else {
                    if (leaderboard.isVip()) {
                        BuffTheme.colors.leaderboard.vip.default.text
                    } else {
                        BuffTheme.colors.leaderboard.standard.default.text
                    }
                },
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                letterSpacing = 14.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            ),
            maxLines = 1
        )
    }
}

@Composable
internal fun LeaderboardData(
    modifier: Modifier = Modifier,
    selectedLeaderboard: LeaderboardEntity?,
    profileIsEnabled: Boolean,
    leaderBoardViewStandings: Map<String, LeaderBoardViewStandings>,
    openProfile: (leaderboard: LeaderboardEntity, user: StandingUser) -> Unit,
    editProfile: () -> Unit,
    onShareClicked: (() -> Unit)? = null
) {
    selectedLeaderboard ?: return
    val list = leaderBoardViewStandings[selectedLeaderboard.id] ?: emptyList()

    val isLoading = list.isEmpty()
    LeaderboardRankings(
        modifier = modifier,
        content = if (isLoading) StandingUser.emptyLists else list,
        metadata = selectedLeaderboard,
        isLoading = isLoading,
        profileIsEnabled = profileIsEnabled,
        openProfile = { user ->
            if (user.currentUser) {
                editProfile.invoke()
            } else {
                openProfile.invoke(selectedLeaderboard, user)
            }
        },
        onShareClicked = onShareClicked
    )

    if (isLoading) {
        LeaderBoardWaitText()
    }
}

@Composable
internal fun LeaderBoardWaitText() {
    Text(
        text = dynamicStringResource(id = R.string.leaderboard_waiting),
        style = BuffTheme.typography.sdk.caption.copy(
            color = BuffTheme.colors.leaderboard.standard.default.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 10.sp.letterSpacingDense(times = 0.05F),
            lineHeight = 11.sp,
            textAlign = TextAlign.Center,
        ),
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth()
    )
}

@Composable
internal fun LeaderboardRankings(
    modifier: Modifier = Modifier,
    metadata: LeaderboardEntity? = null,
    content: List<StandingUser>,
    isLoading: Boolean = false,
    isEditActionsEnabled: Boolean = false,
    profileIsEnabled: Boolean = true,
    openProfile: (userId: StandingUser) -> Unit,
    kickUser: ((user: StandingUser) -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Box(
        modifier = modifier.fillMaxSize(),
        propagateMinConstraints = true
    ) {

        val currentUserIndex = content.indexOfFirst { it.currentUser }
        val currentUser = content.getOrNull(currentUserIndex)
        var headerState by remember { mutableStateOf(HeaderState.HIDE) }
        val listState = rememberLazyListState()

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val numberOfItems = (maxHeight / LEADERBOARD_ITEM_MIN_HEIGHT.dp).toInt()
            val itemHeight = if (numberOfItems > 1) {
                maxHeight / numberOfItems
            } else {
                LEADERBOARD_ITEM_MIN_HEIGHT.dp
            }
            val bannerContent = metadata?.getBannerContent()
            val sponsoredImage = bannerContent?.imageUrl
            val isSponsored = sponsoredImage != null
            LazyColumn(
                state = listState
            ) {
                if (sponsoredImage != null) {
                    item {
                        Image(
                            painter = gifPainter(sponsoredImage) {
                                crossfade(true)
                            },
                            contentDescription = null,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .height(itemHeight * 2)
                                .fillMaxWidth()
                                .conditional(condition = bannerContent.linkTarget != null
                                ) {
                                    clickable {
                                        UriUtils.openWebsiteUrl(context, bannerContent.linkTarget!!)
                                    }
                                }
                        )
                    }
                }

                itemsIndexed(content) { _: Int, item: StandingUser ->
                    LeaderBoardItem(
                        item = item,
                        modifier = Modifier.height(itemHeight),
                        isLoading = isLoading,
                        profileIsEnabled = profileIsEnabled,
                        isEditActionsEnabled = isEditActionsEnabled,
                        isVip = metadata?.isVip() == true,
                        openProfile = openProfile,
                        kickUser = kickUser,
                        onShareClicked = onShareClicked
                    )
                }
            }

            if (currentUser != null) {
                val position = when (headerState) {
                    HeaderState.TOP -> Alignment.TopCenter
                    HeaderState.BOTTOM -> Alignment.BottomCenter
                    HeaderState.CENTER -> Alignment.Center
                    HeaderState.HIDE -> null
                }

                if (position != null) {
                    LeaderBoardItem(
                        item = currentUser,
                        modifier = Modifier
                            .align(position)
                            .height(itemHeight),
                        isEditActionsEnabled = isEditActionsEnabled,
                        isVip = metadata?.isVip() == true,
                        openProfile = openProfile,
                        kickUser = kickUser,
                        onShareClicked = onShareClicked
                    )
                }
            }
            val isSponsoredCurrentlyInDisplay = isSponsored && listState.firstVisibleItemIndex == 0

            if (isSponsoredCurrentlyInDisplay) {
                headerState = when {
                    currentUserIndex >= listState.firstVisibleItemIndex +
                            numberOfItems -> {
                        HeaderState.BOTTOM
                    }
                    currentUserIndex < listState.firstVisibleItemIndex -> {
                        HeaderState.CENTER
                    }
                    else -> {
                        HeaderState.HIDE
                    }
                }
            } else {
                headerState = when {
                    currentUserIndex >= listState.firstVisibleItemIndex +
                            (numberOfItems - if (isSponsored) 1 else 0) -> {
                        HeaderState.BOTTOM
                    }
                    currentUserIndex < listState.firstVisibleItemIndex +
                            if (isSponsored) 0 else 1 -> {
                        HeaderState.TOP
                    }
                    else -> {
                        HeaderState.HIDE
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LeaderBoardScreenPreview() {
    LeaderBoardScreen(
        state = LeaderboardUIState(
            leaderBoards = listOf(LeaderboardUiModel(LeaderboardEntity.empty.copy(id = "test"), null)),
            leaderboardsStandings = mapOf("test" to randomUsersList),
            leaderBoardError = null
        ),
        profileIsEnabled = true,
        signInBannerVisible = false,
        openProfile = { _, _ -> },
        editProfile = {},
        onSignInClicked = {},
        signUpMessage = null
    )
}

@Preview
@Composable
fun LeaderBoardItemPreview() {
    LeaderBoardItem(
        StandingUser.empty,
        openProfile = { },
    )
}
