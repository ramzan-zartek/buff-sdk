package com.buffup.sdk.ui.compose.topContainer

import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.Constants.Animation.EXPAND_ANIMATION_DURATION
import com.buffup.sdk.common.Constants.Url.privacyPolicyUrlIsDefault
import com.buffup.sdk.common.Constants.Url.termsOfServiceUrlIsDefault
import com.buffup.sdk.common.UriUtils
import com.buffup.sdk.common.extensions.getActivity
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.domain.model.getDisplayTitle
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.models.config.FeaturesConfig
import com.buffup.sdk.models.config.isOnlySettings
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.models.leaderboard.isValidUser
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.component.ConfirmationBottomSheet
import com.buffup.sdk.ui.component.ConfirmationMeta
import com.buffup.sdk.ui.component.Destination
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.topContainer.account.ChooseAvatar
import com.buffup.sdk.ui.compose.topContainer.account.EditAccount
import com.buffup.sdk.ui.compose.topContainer.account.SignOutConfirmationSheet
import com.buffup.sdk.ui.compose.topContainer.common.InlineHtmlTextContainer
import com.buffup.sdk.ui.compose.topContainer.friends.*
import com.buffup.sdk.ui.compose.topContainer.leaderboard.Leaderboard
import com.buffup.sdk.ui.compose.topContainer.leaderboard.StandingProfile
import com.buffup.sdk.ui.compose.topContainer.login.*
import com.buffup.sdk.ui.compose.topContainer.settings.Languages
import com.buffup.sdk.ui.compose.topContainer.settings.Settings
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.google.accompanist.navigation.material.BottomSheetNavigator
import com.google.accompanist.navigation.material.ExperimentalMaterialNavigationApi
import com.google.accompanist.navigation.material.ModalBottomSheetLayout
import com.google.accompanist.navigation.material.bottomSheet
import kotlinx.coroutines.delay
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

internal sealed class Screen(val route: String) {

    object Leaderboard : Screen("leaderboardroot") {
        const val LEADERBOARD_TYPE_DEFAULT = "leaderboard_type_default"
        const val LEADERBOARD_TYPE_GROUP = "leaderboard_type_group"
    }

    object Friends : Screen("friendsroot")
    object Profile : Screen("profileroot")
    object Settings : Screen("settingsroot")
}

internal sealed class LeafScreen(
    val route: String,
) {

    companion object {
        const val streamRoot = "stream/{streamId}"
        const val groupRoot = "groups/{groupId}"
        const val channelRoot = "groups/{groupId}/channel/{channelId}"
        const val kickUserRoot = "kickuser/{userId}"
        const val confirmationRoot = "confirmation/{confirmationMeta}"
    }

    fun createRoute(root: Screen) = "${root.route}/$route"

    object ConfirmationSheet : LeafScreen(confirmationRoot) {
        fun createRoute(meta: String) =
            "confirmation/$meta"
    }

    object Languages : LeafScreen("$streamRoot/languages") {
        fun createRoute(streamId: String) = "stream/$streamId/languages"
    }

    object Leaderboard : LeafScreen("$streamRoot/leaderboards") {
        fun createRoute(streamId: String) = "stream/$streamId/leaderboards"
    }

    object GroupLeaderboard : LeafScreen("$streamRoot/$groupRoot/leaderboards") {
        fun createRoute(streamId: String, groupId: String, channelId: String) =
            "stream/$streamId/groups/$groupId/leaderboards?channelId=$channelId"
    }

    object GroupSettings : LeafScreen("$streamRoot/$groupRoot/settings") {
        fun createRoute(streamId: String, groupId: String) =
            "stream/$streamId/groups/$groupId/settings"
    }

    object GroupChat : LeafScreen("$streamRoot/$channelRoot/chat") {
        fun createRoute(streamId: String, groupId: String, channelId: String) =
            "stream/$streamId/groups/$groupId/channel/$channelId/chat"
    }

    object GroupSheet : LeafScreen("$streamRoot/$groupRoot/$confirmationRoot") {
        fun createRoute(streamId: String, groupId: String, meta: String) =
            "stream/$streamId/groups/$groupId/confirmation/$meta"
    }

    object KickUserSheet : LeafScreen("$streamRoot/$groupRoot/$kickUserRoot") {
        fun createRoute(streamId: String, groupId: String, userId: String) =
            "stream/$streamId/groups/$groupId/kickuser/$userId"
    }

    object LeaderboardProfile : LeafScreen(
        "leaderboards/{leaderboardType}/{leaderboardId}/profile/{profileId}"
    ) {
        fun createRoute(
            leaderboardType: String,
            leaderboard: String,
            user: String,
        ): String {
            return "leaderboards/$leaderboardType/$leaderboard/profile/$user"
        }
    }

    object Friends : LeafScreen("$streamRoot/groups") {
        fun createRoute(streamId: String) = "stream/$streamId/groups"
    }

    object JoinGroup : LeafScreen("$streamRoot/groups/join") {
        fun createRoute(streamId: String) = "stream/$streamId/groups/join"
    }

    object GroupLeaderboardProfile : LeafScreen(
        "$streamRoot/groups/leaderboards/{leaderboardType}/{leaderboardId}/profile/{profileId}"
    ) {
        fun createRoute(
            leaderboardType: String,
            leaderboard: String,
            user: String
        ): String {
            return "$streamRoot/groups/leaderboards/$leaderboardType/$leaderboard/profile/$user"
        }
    }

    object Settings : LeafScreen("$streamRoot/settings") {
        fun createRoute(streamId: String) = "stream/$streamId/settings"
    }

    object EditAccount : LeafScreen("account") {
        fun createRoute() = "account"
    }

    object SignOutConfirmation : LeafScreen("account/signout/confirmation") {
        fun createRoute() = "account/signout/confirmation"
    }

    object ChooseAvatar : LeafScreen("account/profilepictures") {
        fun createRoute() = "account/profilepictures"
    }

    object CentralSignIn : LeafScreen("centralsignin") {
        fun createRoute() = "centralsignin"
    }

    object SignInWithEmail : LeafScreen("signinwithemail") {
        fun createRoute() = "signinwithemail"
    }

    object VerifySignInEmail : LeafScreen("verifysigninemail/{email}/{isSignup}") {
        fun createRoute(email: String, isSignup: Boolean) = "verifysigninemail/$email/$isSignup"
    }

    object TermsOfService : LeafScreen("termsofservice") {
        fun createRoute() = "termsofservice"
    }

    object PrivacyPolicy : LeafScreen("privacypolicy") {
        fun createRoute() = "privacypolicy"
    }

    object SignInSetup : LeafScreen("signinsetup") {
        fun createRoute() = "signinsetup"
    }
}

internal data class TabMetadata(
    val title: String,
    @DrawableRes val iconNormal: Int,
    @DrawableRes val iconActive: Int,
    val showNotification: Boolean
)

@OptIn(ExperimentalMaterialNavigationApi::class)
@Composable
internal fun BottomBarNavigation(
    modifier: Modifier = Modifier,
    streamId: String,
    component: KoinComponent,
    navController: NavHostController,
    bottomSheetNavigator: BottomSheetNavigator,
    contentHorizontalAlignment: HorizontalAlignment,
    contentVerticalAlignment: VerticalAlignment,
    isSecondScreen: Boolean,
    showLeaderboards: Boolean,
    routeToHandle: String? = null,
    collapseScoreTray: (() -> Unit)? = null,
    onExitApp: (() -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    val streamViewModel = remember { component.getStreamScoped<StreamViewModel>(streamId) }
    val buffsViewModel = remember { component.getStreamScoped<BuffsViewModel>(streamId) }
    val groupUiState = groupViewModel.groupUiState.collectAsState()
    val sdkConfig by streamViewModel.sdkConfig.observeAsState()
    val features = sdkConfig?.features
    val profileIsEnabled = features?.profileNavigationTabConfig?.enabled != false
    val chatIsEnabled = features?.chatNavigationTabConfig?.enabled != false
    val context = LocalContext.current
    val signUpPages = listOf(
        LeafScreen.CentralSignIn,
        LeafScreen.SignInSetup,
        LeafScreen.SignInWithEmail,
        LeafScreen.VerifySignInEmail,
        LeafScreen.PrivacyPolicy,
        LeafScreen.TermsOfService
    )

    var handleRoute by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(EXPAND_ANIMATION_DURATION.toLong())
        handleRoute = routeToHandle != null
    }

    val backgroundShape = when (contentHorizontalAlignment) {
        HorizontalAlignment.LEFT -> RoundedCornerShape(
            topStart = if (contentVerticalAlignment == VerticalAlignment.BOTTOM) 4.dp else 0.dp,
            topEnd = 4.dp,
            bottomStart = if (contentVerticalAlignment == VerticalAlignment.BOTTOM) 0.dp else 4.dp,
            bottomEnd = 4.dp,
        )
        HorizontalAlignment.RIGHT -> RoundedCornerShape(
            topStart = 4.dp,
            topEnd = if (contentVerticalAlignment == VerticalAlignment.BOTTOM) 4.dp else 0.dp,
            bottomStart = 4.dp,
            bottomEnd = if (contentVerticalAlignment == VerticalAlignment.BOTTOM) 0.dp else 4.dp,
        )
        HorizontalAlignment.UNSPECIFIED -> RectangleShape
    }

    val navigateToTerms = {
        if (termsOfServiceUrlIsDefault()) {
            navController.navigate(LeafScreen.TermsOfService.createRoute())
        } else {
            UriUtils.openWebsiteUrl(
                context = context,
                url = Constants.Url.getTermsOfServiceUrl().replace(
                    Constants.Url.CLIENT_NAME,
                    BuffSdk.getClientScope().account
                ),
            )
        }
    }

    val navigateToPrivacyPolicy = {
        if (privacyPolicyUrlIsDefault()) {
            navController.navigate(LeafScreen.PrivacyPolicy.createRoute())
        } else {
            UriUtils.openWebsiteUrl(
                context = context,
                url = Constants.Url.getPrivacyPolicyUrl().replace(
                    Constants.Url.CLIENT_NAME,
                    BuffSdk.getClientScope().account
                ),
            )
        }
    }
    val currentDestination = navController.currentBackStackEntryAsState()
    Scaffold(
        modifier = modifier
            .background(
                color = Color.Transparent,
                shape = backgroundShape,
            )
            .clip(backgroundShape),
        backgroundColor = Color.Transparent,
        bottomBar = {
            if (currentDestination.value?.destination?.route !in signUpPages.map { it.route }) {
                BottomBarTabs(
                    navController = navController,
                    features = features,
                    newMessage = groupUiState.value.newMessage,
                    collapseScoreTray = collapseScoreTray,
                    showLeaderboards = showLeaderboards,
                    onExitApp = onExitApp
                )
            }
        },
    ) { innerPadding ->
        ModalBottomSheetLayout(
            bottomSheetNavigator = bottomSheetNavigator,
            sheetBackgroundColor = Color.Transparent,
        ) {
            NavHost(
                navController = navController,
                startDestination = features.getInitialPage(showLeaderboards).route,
                modifier = Modifier.padding(innerPadding)
            ) {
                addLeaderboardTopLevel(
                    navController,
                    streamId,
                    component,
                    profileIsEnabled,
                    onShareClicked = onShareClicked
                )
                addFriendsTopLevel(
                    navController,
                    streamId,
                    component,
                    innerPadding,
                    isSecondScreen,
                    profileIsEnabled,
                    chatIsEnabled,
                    onShareClicked
                )
                addProfileTopLevel(navController, streamId, component)
                addSettingsTopLevel(
                    navController,
                    streamId,
                    component,
                    innerPadding,
                    isSecondScreen,
                    profileIsEnabled,
                    navigateToTerms,
                    navigateToPrivacyPolicy
                )
                addConfirmationSheet(navController, innerPadding, streamId)
                addSignWithEmail(
                    navController,
                    component,
                    streamId,
                    navigateToTerms,
                    navigateToPrivacyPolicy
                )
                addCentralSignIn(navController, navigateToTerms, navigateToPrivacyPolicy)
                addVerifySignInEmail(navController, streamId, component)
                addTermsOfService(navController, component)
                addPrivacyPolicy(navController, component)
                addSignInSetup(navController, component, buffsViewModel)
                addKickUserConfirmationSheet(navController, innerPadding, streamId, component)
            }
        }
    }
    if (handleRoute && routeToHandle != null) {
        navController.navigate(routeToHandle)
        handleRoute = false
    }
}

@Composable
internal fun BottomBarTabs(
    navController: NavHostController,
    newMessage: Boolean,
    features: FeaturesConfig?,
    showLeaderboards: Boolean = false,
    collapseScoreTray: (() -> Unit)? = null,
    onExitApp: (() -> Unit)? = null
) {
    val items = mutableListOf<Pair<TabMetadata, Screen>>()
    if (showLeaderboards) {
        if (features?.leaderboardNavigationTabConfig?.enabled != false) {
            items.add(
                TabMetadata(
                    title = dynamicStringResource(id = R.string.general_leaderboard),
                    iconNormal = R.drawable.sportbuff_ic_tab_leaderboard_outline,
                    iconActive = R.drawable.sportbuff_ic_tab_leaderboard_filled,
                    showNotification = false
                ) to Screen.Leaderboard
            )
        }
       /*if (features?.friendsNavigationTabConfig?.enabled != false) {
            items.add(
                TabMetadata(
                    title = dynamicStringResource(id = R.string.general_friends),
                    iconNormal = R.drawable.sportbuff_ic_tab_friends_outline,
                    iconActive = R.drawable.sportbuff_ic_tab_friends_filled,
                    showNotification = newMessage
                ) to Screen.Friends
            )
        } */
    }
    if (features?.profileNavigationTabConfig?.enabled != false) {
        items.add(
            TabMetadata(
                title = dynamicStringResource(id = R.string.general_profile),
                iconNormal = R.drawable.sportbuff_ic_tab_profile,
                iconActive = R.drawable.sportbuff_ic_tab_profile_filled,
                showNotification = false
            ) to Screen.Profile
        )
    }
    items.add(
        TabMetadata(
            title = dynamicStringResource(id = R.string.general_settings),
            iconNormal = R.drawable.sportbuff_ic_tab_settings_outline,
            iconActive = R.drawable.sportbuff_ic_tab_settings_filled,
            showNotification = false
        ) to Screen.Settings
    )

    BottomNavigation(
        modifier = Modifier
            .conditional(
                condition = features?.isOnlySettings() == true,
                ifBlock = {
                    height(0.dp)
                },
                elseBlock = {
                    wrapContentHeight()
                }
            ),
        backgroundColor = BuffTheme.colors.navBar.default.background
    ) {
        val context = LocalContext.current
        val lifeCycleOwner = LocalLifecycleOwner.current
        DisposableEffect(Unit) {
            var callback: OnBackPressedCallback? = null
            (context.getActivity() as? ComponentActivity)?.let { activity ->
                callback = object : OnBackPressedCallback(
                    true
                ) {
                    override fun handleOnBackPressed() {
                        if (navController.currentDestination == navController.graph.findStartDestination()) {
                            collapseScoreTray?.invoke() ?: onExitApp?.invoke()
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
                activity.onBackPressedDispatcher.addCallback(
                    lifeCycleOwner,
                    callback!!
                )
            }
            onDispose {
                callback?.remove()
            }
        }
        val navBackStackEntry = navController.currentBackStackEntryAsState().value
        val currentDestination = navBackStackEntry?.destination
        items.iterator().forEach { (tab, screen) ->
            val isSelected = currentDestination?.hierarchy?.any {
                it.route == screen.route
            } == true

            val tabBackground: Color
            val tabIconDrawableRes: Int
            if (isSelected) {
                tabBackground = BuffTheme.colors.navBar.selected.background
                tabIconDrawableRes = tab.iconActive
            } else {
                tabBackground = BuffTheme.colors.navBar.default.background
                tabIconDrawableRes = tab.iconNormal
            }

            Row(
                modifier = Modifier
                    .weight(weight = 1F)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                BottomNavigationItem(
                    icon = {
                        if (tab.showNotification && features?.chatNavigationTabConfig?.enabled != false) {
                            BadgedBox(badge = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFFFF0000), shape = CircleShape)
                                )
                            }) {
                                Icon(
                                    painter = painterResource(id = tabIconDrawableRes),
                                    contentDescription = null,
                                )
                            }
                        } else {
                            Icon(
                                painter = painterResource(id = tabIconDrawableRes),
                                contentDescription = null,
                            )
                        }
                    },
                    label = {
                        BoxWithConstraints {
                            Text(
                                modifier = Modifier
                                    .wrapContentWidth(unbounded = true)
                                    .requiredWidth(maxWidth + 24.dp), // 24.dp = the padding * 2
                                text = tab.title,
                                style = BuffTheme.typography.sdk.overline.copy(
                                    fontSize = 10.sp,
                                    fontStyle = FontStyle.Normal,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = TextUnit.Unspecified,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center,
                                ),
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        }
                    },
                    modifier = Modifier.background(
                        color = tabBackground,
                        shape = RoundedCornerShape(size = 4.dp),
                    ),
                    alwaysShowLabel = true,
                    selectedContentColor = BuffTheme.colors.navBar.selected.text,
                    unselectedContentColor = BuffTheme.colors.navBar.default.text,
                    selected = isSelected,
                    onClick = {
                        navController.navigate(screen.route) {
                            launchSingleTop = true
                            restoreState = false
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterialNavigationApi::class)
internal fun NavGraphBuilder.addConfirmationSheet(
    navController: NavController,
    innerPadding: PaddingValues,
    streamId: String
) {
    bottomSheet(
        route = LeafScreen.ConfirmationSheet.route
    ) {
        val confirmationMeta = it.arguments?.getString("confirmationMeta")
        if (confirmationMeta != null) {
            val confirmationMetaData = ConfirmationMeta.getConfirmationMeta(confirmationMeta)
            ConfirmationBottomSheet(
                innerPadding = innerPadding,
                confirmationMeta = confirmationMetaData,
                onNegativeClick = {
                    navController.navigate(Screen.Friends.route) {
                        popUpTo(Screen.Friends.route) { inclusive = true }
                    }
                },
                onNeutralClick = {
                    navController.navigate(Screen.Friends.route) {
                        popUpTo(Screen.Friends.route) { inclusive = true }
                    }
                    if (confirmationMetaData.destination == Destination.JOIN_GROUP) {
                        navController.navigate(LeafScreen.JoinGroup.createRoute(streamId = streamId))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterialNavigationApi::class)
internal fun NavGraphBuilder.addKickUserConfirmationSheet(
    navController: NavController,
    innerPadding: PaddingValues,
    streamId: String,
    component: KoinComponent
) {
    bottomSheet(
        route = LeafScreen.KickUserSheet.route
    ) {
        val confirmationMetaData =
            ConfirmationMeta.getKickUserFromGroupConfirmation(navController.context)
        val userId = it.arguments?.getString("userId") ?: ""
        val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
        ConfirmationBottomSheet(
            innerPadding = innerPadding,
            confirmationMeta = confirmationMetaData,
            onNegativeClick = {
                groupViewModel.kickUser(userId)
                navController.navigate(Screen.Friends.route) {
                    popUpTo(Screen.Friends.route) { inclusive = true }
                }
            },
            onNeutralClick = {
                navController.navigate(Screen.Friends.route) {
                    popUpTo(Screen.Friends.route) { inclusive = true }
                }
            }
        )
    }
}

internal fun NavGraphBuilder.addLeaderboardTopLevel(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    profileIsEnabled: Boolean,
    onShareClicked: (() -> Unit)? = null
) {
    navigation(
        route = Screen.Leaderboard.route,
        startDestination = LeafScreen.Leaderboard.createRoute(streamId)
    ) {
        addLeaderboard(navController, streamId, component, profileIsEnabled, onShareClicked)
        addLeaderboardProfile(navController, streamId, component, LeafScreen.LeaderboardProfile)
    }
}

private fun NavGraphBuilder.addLeaderboard(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    profileIsEnabled: Boolean,
    onShareClicked: (() -> Unit)? = null
) {
    composable(route = LeafScreen.Leaderboard.createRoute(streamId)) {
        Leaderboard(
            streamId = streamId,
            component = component,
            profileIsEnabled = profileIsEnabled,
            openProfile = { leaderboard, user ->
                if (user.isValidUser()) {
                    navController.navigate(
                        LeafScreen.LeaderboardProfile.createRoute(
                            leaderboardType = Screen.Leaderboard.LEADERBOARD_TYPE_DEFAULT,
                            leaderboard = leaderboard.id,
                            user = user.id,
                        )
                    )
                }
            },
            editProfile = {
                navController.navigate(Screen.Profile.route)
            },
            onSignInClicked = {
                navController.navigate(LeafScreen.CentralSignIn.createRoute())
            },
            onShareClicked = onShareClicked
        )
    }
}

internal fun NavGraphBuilder.addLeaderboardProfile(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    route: LeafScreen
) {
    composable(
        route = route.route,
        arguments = listOf(
            navArgument("leaderboardType") { type = NavType.StringType },
            navArgument("leaderboardId") { type = NavType.StringType },
            navArgument("profileId") { type = NavType.StringType },
        )
    ) {

        val leaderboardId = it.arguments?.getString("leaderboardId")
        val profileId = it.arguments?.getString("profileId")

        val standingUser: StandingUser?
        val boardType: String?
        val toTitleCase = { name: String -> name.replaceFirstChar { text -> text.uppercase() } }

        val leaderboardType = it.arguments?.getString("leaderboardType")
        var canKickUser = false
        var groupId = ""
        when (leaderboardType) {
            Screen.Leaderboard.LEADERBOARD_TYPE_DEFAULT -> {
                val leaderBoardViewModel = remember {
                    component.getStreamScoped<LeaderBoardViewModel>(streamId)
                }
                val leaderboardUIState by leaderBoardViewModel.leaderBoardUIState.observeAsState()
                standingUser = leaderboardUIState?.leaderboardsStandings?.get(leaderboardId)
                    ?.find { item -> item.id == profileId }
                val leaderboard = leaderboardUIState?.leaderBoards?.map { it.leaderboard }?.find { item ->
                    item.id == leaderboardId
                }
                boardType = leaderboard?.getDisplayTitle()?.let(toTitleCase) ?: leaderboard?.name
                standingUser?.id?.let { userId ->
                    val groupUserKickData =
                        leaderBoardViewModel.checkIfUserCanBeKickedFromGroup(userId)
                    canKickUser = groupUserKickData.canBeKicked
                    groupId = groupUserKickData.groupId ?: ""
                }
            }
            Screen.Leaderboard.LEADERBOARD_TYPE_GROUP -> {
                val groupViewModel = remember {
                    component.getStreamScoped<GroupViewModel>(streamId)
                }
                val leaderboardUIState by groupViewModel.leaderboardUiStateState.collectAsState()
                standingUser = leaderboardUIState.standingUsers.find { item ->
                    item.id == profileId
                }
                boardType = leaderboardUIState.group.name.let(toTitleCase)
                canKickUser = leaderboardUIState.group.isOwner
                groupId = leaderboardUIState.group.id
            }
            else -> {
                standingUser = null
                boardType = null
            }
        }
        if (standingUser != null) {
            val settingsViewModel = remember {
                component.getStreamScoped<SettingsViewModel>(streamId)
            }
            StandingProfile(
                settingsViewModel = settingsViewModel,
                source = dynamicStringResource(id = R.string.general_leaderboard),
                boardType = boardType.orEmpty(),
                user = standingUser,
                onBackPressed = { navController.navigateUp() },
                isEditActionsEnabled = canKickUser,
                kickUser = { user ->
                    navController.navigate(
                        LeafScreen.KickUserSheet.createRoute(
                            streamId = streamId,
                            groupId = groupId,
                            userId = user.id
                        )
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterialNavigationApi::class)
internal fun NavGraphBuilder.addFriendsTopLevel(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    innerPadding: PaddingValues,
    isSecondScreenMode: Boolean,
    profileIsEnabled: Boolean,
    chatIsEnabled: Boolean,
    onShareClicked: (() -> Unit)? = null
) {
    navigation(
        route = Screen.Friends.route,
        startDestination = LeafScreen.Friends.createRoute(streamId)
    ) {
        addFriendsGroup(navController, streamId, component)
        addGroupLeaderboard(
            navController,
            streamId,
            component,
            profileIsEnabled,
            chatIsEnabled,
            onShareClicked
        )
        addGroupSettings(navController, streamId, component)
        addGroupChat(navController, streamId, component, isSecondScreenMode)
        addJoinGroup(navController, streamId, component)
        addGroupConfirmationSheet(navController, streamId, component, innerPadding)
        addLeaderboardProfile(
            navController,
            streamId,
            component,
            LeafScreen.GroupLeaderboardProfile
        )
    }
}

@OptIn(ExperimentalMaterialNavigationApi::class)
private fun NavGraphBuilder.addGroupConfirmationSheet(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    innerPadding: PaddingValues,
) {
    bottomSheet(
        route = LeafScreen.GroupSheet.route
    ) {
        val confirmationMeta = it.arguments?.getString("confirmationMeta")
        val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }

        if (confirmationMeta != null) {
            val confirmationMetaData = ConfirmationMeta.getConfirmationMeta(confirmationMeta)
            GroupConfirmationSheet(
                component = component,
                streamId = streamId,
                innerPadding = innerPadding,
                confirmationMeta = confirmationMetaData,
                onPositiveClick = {
                    groupViewModel.refreshInviteCode()
                    navController.popBackStack()
                },
                onNegativeClick = {
                    navController.navigate(Screen.Friends.route) {
                        popUpTo(Screen.Friends.route) { inclusive = true }
                    }
                    if (confirmationMetaData.destination == Destination.JOIN_GROUP) {
                        navController.navigate(LeafScreen.JoinGroup.createRoute(streamId = streamId))
                    }
                },
                onNeutralClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}

private fun NavGraphBuilder.addGroupLeaderboard(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    profileIsEnabled: Boolean,
    chatIsEnabled: Boolean,
    onShareClicked: (() -> Unit)? = null
) {
    composable(route = LeafScreen.GroupLeaderboard.route) {
        val groupId = it.arguments?.getString("groupId") ?: ""
        val channelId = it.arguments?.getString("channelId") ?: ""
        GroupLeaderboard(
            streamId = streamId,
            groupId = groupId,
            channelID = channelId,
            component = component,
            profileIsEnabled = profileIsEnabled,
            chatIsEnabled = chatIsEnabled,
            openProfile = { userId, leaderBoardId ->
                if (userId.isNotEmpty()) {
                    navController.navigate(
                        LeafScreen.GroupLeaderboardProfile.createRoute(
                            leaderboardType = Screen.Leaderboard.LEADERBOARD_TYPE_GROUP,
                            leaderboard = leaderBoardId,
                            user = userId
                        )
                    )
                }
            },
            editProfile = {
                navController.navigate(LeafScreen.EditAccount.createRoute())
            },
            openSettings = { gID ->
                navController.navigate(
                    LeafScreen.GroupSettings.createRoute(
                        streamId = streamId,
                        groupId = gID
                    )
                )
            },
            openChat = { gID, cID ->
                navController.navigate(
                    LeafScreen.GroupChat.createRoute(
                        streamId = streamId,
                        groupId = gID,
                        channelId = cID
                    )
                )
            },
            groupRemoved = {
                navController.navigate(Screen.Friends.route) {
                    popUpTo(Screen.Friends.route) { inclusive = true }
                }
            },
            kickUser = { user ->
                navController.navigate(
                    LeafScreen.KickUserSheet.createRoute(
                        streamId = streamId,
                        groupId = groupId,
                        userId = user.id
                    )
                )
            },
            onShareClicked = onShareClicked
        )
    }
}

private fun NavGraphBuilder.addJoinGroup(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
) {
    composable(route = LeafScreen.JoinGroup.route) {
        JoinGroup(
            navController = navController,
            streamId = streamId,
            component = component,
            onBackPressed = { navController.popBackStack() },
            showConfirmation = { meta ->
                navController.navigate(
                    LeafScreen.ConfirmationSheet.createRoute(meta = meta.toString())
                )
            },
            showLeaderboard = { groupId, channelId ->
                navController.navigate(
                    route = LeafScreen.GroupLeaderboard.createRoute(
                        streamId = streamId,
                        groupId = groupId,
                        channelId = channelId ?: ""
                    )
                ) {
                    popUpTo(Screen.Leaderboard.route) { inclusive = true }
                }
            },
        )
    }
}

private fun NavGraphBuilder.addGroupChat(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    isSecondScreenMode: Boolean = false
) {
    composable(route = LeafScreen.GroupChat.route) {
        val channelId = it.arguments?.getString("channelId") ?: ""
        GroupChat(
            streamId = streamId,
            channelId = channelId,
            component = component,
            isSecondScreenMode = isSecondScreenMode,
            backPressed = {
                navController.popBackStack()
            },
        )
    }
}

private fun NavGraphBuilder.addGroupSettings(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
) {
    composable(route = LeafScreen.GroupSettings.route) {
        val groupId = it.arguments?.getString("groupId") ?: ""
        GroupSetting(
            navController = navController,
            streamId = streamId,
            groupId = groupId,
            component = component,
            backPressed = {
                navController.popBackStack()
            },
            backToHome = {
                navController.navigate(Screen.Friends.route) {
                    popUpTo(Screen.Friends.route) { inclusive = true }
                }
            },
            showConfirmation = { id, meta ->
                navController.navigate(
                    LeafScreen.GroupSheet.createRoute(streamId, id, meta.toString())
                )
            }
        )
    }
}

internal fun NavGraphBuilder.addFriendsGroup(
    navController: NavController,
    streamId: String,
    component: KoinComponent
) {
    composable(
        route = LeafScreen.Friends.createRoute(streamId)
    ) {
        Friends(
            navController = navController,
            streamId = streamId,
            component = component,
            onJoinClicked = {
                navController.navigate(LeafScreen.JoinGroup.createRoute(streamId = streamId))
            },
            showConfirmation = { groupId, meta ->
                navController.navigate(
                    LeafScreen.GroupSheet.createRoute(streamId, groupId, meta.toString())
                )
            },
            showLeaderboard = { groupId, channelId ->
                navController.navigate(
                    LeafScreen.GroupLeaderboard.createRoute(
                        streamId = streamId,
                        groupId = groupId,
                        channelId = channelId ?: ""
                    )
                ) {
                    popUpTo(Screen.Friends.route) { inclusive = true }
                }
            }
        )
    }
}

internal fun NavGraphBuilder.addProfileTopLevel(
    navController: NavController,
    streamId: String,
    component: KoinComponent
) {
    navigation(
        route = Screen.Profile.route,
        startDestination = LeafScreen.EditAccount.createRoute()
    ) {
        addEditAccount(navController, streamId, component)
        addChooseAvatar(navController, streamId, component)
    }
}

internal fun NavGraphBuilder.addSettingsTopLevel(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    innerPadding: PaddingValues,
    isSecondScreen: Boolean,
    profileIsEnabled: Boolean,
    navigateToTerms: () -> Unit,
    navigateToPrivacyPolicy: () -> Unit
) {
    navigation(
        route = Screen.Settings.route,
        startDestination = LeafScreen.Settings.createRoute(streamId)
    ) {
        addSettings(
            navController,
            streamId,
            component,
            isSecondScreen,
            profileIsEnabled,
            navigateToTerms,
            navigateToPrivacyPolicy
        )
        addLanguages(navController, streamId, component)
        addSignOutConfirmationSheet(navController, streamId, component, innerPadding)
    }
}

private fun NavGraphBuilder.addEditAccount(
    navController: NavController,
    streamId: String,
    component: KoinComponent
) {
    composable(
        route = LeafScreen.EditAccount.createRoute()
    ) {
        EditAccount(
            streamId = streamId,
            component = component,
            onEmailUpdateRequested = { email ->
                navController.navigate(
                    LeafScreen.VerifySignInEmail.createRoute(email = email, isSignup = false),
                )
            },
            onProfilePictureClicked = {
                navController.navigate(LeafScreen.ChooseAvatar.createRoute())
            },
            onSignInClicked = {
                navController.navigate(LeafScreen.CentralSignIn.createRoute())
            }
        )
    }
}

private fun NavGraphBuilder.addChooseAvatar(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
) {
    composable(
        route = LeafScreen.ChooseAvatar.route
    ) {
        ChooseAvatar(
            streamId = streamId,
            component = component,
            onBackPressed = {
                navController.navigateUp()
            }
        )
    }
}

@OptIn(ExperimentalMaterialNavigationApi::class)
private fun NavGraphBuilder.addSignOutConfirmationSheet(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    innerPadding: PaddingValues,
) {
    bottomSheet(route = LeafScreen.SignOutConfirmation.route) {
        SignOutConfirmationSheet(
            component = component,
            innerPadding = innerPadding,
            onSignOutComplete = {
                navController.popBackStack(
                    route = LeafScreen.Settings.createRoute(streamId = streamId),
                    inclusive = false,
                )
            },
            onCancelled = navController::popBackStack,
        )
    }
}

private fun NavGraphBuilder.addSettings(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
    isSecondScreen: Boolean,
    profileIsEnabled: Boolean,
    navigateToTerms: () -> Unit,
    navigateToPrivacyPolicy: () -> Unit
) {
    composable(
        route = LeafScreen.Settings.createRoute(streamId)
    ) {
        Settings(
            streamId, component,
            isSecondScreen = isSecondScreen,
            profileIsEnabled = profileIsEnabled,
            editAccount = {
                navController.navigate(Screen.Profile.route)
            },
            selectLanguage = {
                navController.navigate(LeafScreen.Languages.createRoute(streamId))
            },
            onSignInClicked = {
                navController.navigate(LeafScreen.CentralSignIn.createRoute())
            },
            onSignOutClicked = {
                navController.navigate(LeafScreen.SignOutConfirmation.createRoute())
            },
            onNavigateToTerms = {
                navigateToTerms.invoke()
            },
            onNavigateToPrivacy = {
                navigateToPrivacyPolicy.invoke()
            }
        )
    }
}

private fun NavGraphBuilder.addLanguages(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
) {
    composable(
        route = LeafScreen.Languages.createRoute(streamId)
    ) {
        Languages(streamId, component) {
            navController.navigateUp()
        }
    }
}

private fun NavGraphBuilder.addCentralSignIn(
    navController: NavController,
    navigateToTerms: () -> Unit,
    navigateToPrivacyPolicy: () -> Unit
) {
    composable(route = LeafScreen.CentralSignIn.route) {
        CentralSignIn(
            onBackPressed = { navController.navigateUp() },
            onLogin = {
                BuffSdk.onSignUp?.invoke()
                    ?: navController.navigate(LeafScreen.SignInWithEmail.createRoute())
            },
            onNavigateToTerms = {
                navigateToTerms.invoke()
            },
            onNavigateToPrivacy = {
                navigateToPrivacyPolicy.invoke()
            }
        )
    }
}

private fun NavGraphBuilder.addSignWithEmail(
    navController: NavController,
    component: KoinComponent,
    streamId: String,
    navigateToTerms: () -> Unit,
    navigateToPrivacyPolicy: () -> Unit
) {
    composable(route = LeafScreen.SignInWithEmail.route) {
        SignInWithEmail(
            component = component,
            streamId = streamId,
            onBackPressed = { navController.navigateUp() },
            onPasscodeRequestSuccessful = { email ->
                navController.navigate(
                    LeafScreen.VerifySignInEmail.createRoute(
                        email = email,
                        isSignup = true,
                    )
                )
            },
            onNavigateToTerms = {
                navigateToTerms.invoke()
            },
            onNavigateToPrivacy = {
                navigateToPrivacyPolicy.invoke()
            }
        )
    }
}

private fun NavGraphBuilder.addVerifySignInEmail(
    navController: NavController,
    streamId: String,
    component: KoinComponent,
) {
    composable(
        route = LeafScreen.VerifySignInEmail.route,
        arguments = listOf(
            navArgument("email") { type = NavType.StringType },
            navArgument("isSignup") { type = NavType.BoolType },
        )
    ) {
        val emailAddress = requireNotNull(it.arguments?.getString("email"))
        val isSignup = it.arguments?.getBoolean("isSignup") ?: true

        val accountViewModel = remember { component.get<AccountViewModel>() }
        val authViewModel = remember { component.getStreamScoped<AuthViewModel>(streamId) }
        val passcodeStateHolder = remember { mutableStateOf(PasscodeStateHolder()) }
        val genericErrorMessage = dynamicStringResource(id = R.string.error_unknown)
        val passcodeSentSuccessful = dynamicStringResource(id = R.string.auth_emailSent)
        val passcodeResendMessage = dynamicStringResource(id = R.string.auth_sendingPasscode)
        val passcodeVerifyingMessage = dynamicStringResource(id = R.string.auth_verifyingPasscode)

        DisposableEffect(Unit) {
            onDispose {
                accountViewModel.release()
            }
        }

        SignInWithEmailPasscode(
            emailAddress = emailAddress,
            passcodeStateHolder = passcodeStateHolder,
            onBackPressed = { navController.navigateUp() },
            onPasscodeResend = { email ->
                passcodeStateHolder.value = PasscodeStateHolder(
                    infoMessage = passcodeResendMessage,
                )
                authViewModel.signInUsingEmail(
                    email = email,
                    onSuccess = {
                        passcodeStateHolder.value = PasscodeStateHolder(
                            successMessage = passcodeSentSuccessful,
                            icon = R.drawable.sportbuff_ic_sent
                        )
                    },
                    onError = {
                        passcodeStateHolder.value = PasscodeStateHolder(
                            errorMessage = genericErrorMessage,
                        )
                    },
                    onReset = {
                        passcodeStateHolder.value = PasscodeStateHolder()
                    }
                )
            },
            onPasscodeComplete = { email, code ->
                passcodeStateHolder.value = PasscodeStateHolder(
                    infoMessage = passcodeVerifyingMessage,
                )
                if (isSignup) {
                    authViewModel.verifyEmailOTP(
                        email = email,
                        oneTimePassword = code,
                        onSuccess = {
                            navController.navigate(LeafScreen.SignInSetup.createRoute())
                        },
                        onError = {
                            passcodeStateHolder.value = PasscodeStateHolder(
                                invalid = true,
                            )
                        },
                    )
                } else {
                    accountViewModel.updateEmail(
                        email = email,
                        oneTimePassword = code,
                        onSuccess = {
                            navController.popBackStack(
                                route = LeafScreen.EditAccount.createRoute(),
                                inclusive = false,
                            )
                        },
                        onError = {
                            passcodeStateHolder.value = PasscodeStateHolder(
                                invalid = true,
                            )
                        },
                    )
                }
            },
        )
    }
}

private fun NavGraphBuilder.addTermsOfService(
    navController: NavController,
    component: KoinComponent
) {
    composable(route = LeafScreen.TermsOfService.createRoute()) {
        InlineHtmlTextContainer(
            component = component,
            title = dynamicStringResource(id = R.string.general_termsOfService),
            sourceURL = Constants.Url.getTermsOfServiceUrl().replace(
                Constants.Url.CLIENT_NAME,
                BuffSdk.getClientScope().account
            ),
            onBackPressed = { navController.navigateUp() },
        )
    }
}

private fun NavGraphBuilder.addPrivacyPolicy(
    navController: NavController,
    component: KoinComponent
) {
    composable(route = LeafScreen.PrivacyPolicy.createRoute()) {
        InlineHtmlTextContainer(
            component = component,
            title = dynamicStringResource(id = R.string.general_privacyPolicy),
            sourceURL = Constants.Url.getPrivacyPolicyUrl().replace(
                Constants.Url.CLIENT_NAME,
                BuffSdk.getClientScope().account
            ),
            onBackPressed = { navController.navigateUp() },
        )
    }
}

private fun NavGraphBuilder.addSignInSetup(
    navController: NavController,
    component: KoinComponent,
    buffsViewModel: BuffsViewModel
) {
    composable(route = LeafScreen.SignInSetup.createRoute()) {
        SignInSetup(
            component = component,
            onSetupComplete = {
                navController.popBackStack(
                    route = LeafScreen.CentralSignIn.createRoute(),
                    inclusive = true,
                )
                buffsViewModel.getInitialBuff()
            },
            onProfilePictureClicked = {
                navController.navigate(LeafScreen.ChooseAvatar.createRoute())
            }
        )
    }
}

private fun FeaturesConfig?.getInitialPage(showLeaderboards: Boolean): Screen {
    if (this == null) {
        return if (showLeaderboards) Screen.Leaderboard else Screen.Profile
    }
    return when {
        leaderboardNavigationTabConfig.enabled && showLeaderboards -> {
            Screen.Leaderboard
        }
        friendsNavigationTabConfig.enabled && showLeaderboards -> {
            Screen.Friends
        }
        profileNavigationTabConfig.enabled -> {
            Screen.Profile
        }
        else -> {
            Screen.Settings
        }
    }
}
