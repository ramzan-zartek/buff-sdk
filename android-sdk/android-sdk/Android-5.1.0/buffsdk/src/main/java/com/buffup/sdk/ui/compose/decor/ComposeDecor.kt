package com.buffup.sdk.ui.compose.decor

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.LayoutDirection
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.SwipeableDefaults
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.map
import androidx.navigation.compose.rememberNavController
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.compose.asAndroidBitmapOrNull
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.reactions.ReactionUiModel
import com.buffup.sdk.ui.compose.reactions.Reactions
import com.buffup.sdk.ui.compose.topContainer.LeafScreen
import com.buffup.sdk.ui.compose.topContainer.Screen
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.log.BuffLogger
import com.buffup.sdk.ui.notifications.NotificationsState
import com.buffup.sdk.ui.notifications.NotificationsViewModel
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.insets.systemBarsPadding
import com.google.accompanist.navigation.material.BottomSheetNavigator
import com.google.accompanist.navigation.material.ExperimentalMaterialNavigationApi
import dev.shreyaspatil.capturable.Capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import timber.log.Timber

@OptIn(ExperimentalMaterialNavigationApi::class, ExperimentalMaterialApi::class)
@Composable
internal fun ComposeDecor(
    component: KoinComponent,
    streamId: String,
    isSecondScreen: Boolean,
    qrContent: String?,
    buffsViewModel: BuffsViewModel,
    leaderBoardViewModel: LeaderBoardViewModel,
    scoreViewModel: ScoreViewModel,
    settingsViewModel: SettingsViewModel,
    groupViewModel: GroupViewModel,
    notificationsViewModel: NotificationsViewModel,
    streamViewModel: StreamViewModel,
    buffsContainerVisibilityState: State<Boolean>,
    buffsMarginsState: State<PercentageMargins>,
    buffsHorizontalAlignmentState: State<HorizontalAlignment>,
    buffsVerticalAlignmentState: State<VerticalAlignment>,
    contentHorizontalAlignmentState: State<HorizontalAlignment>,
    contentVerticalAlignmentState: State<VerticalAlignment>,
    decorVisibilityState: State<Boolean>,
    decorMarginsState: State<PercentageMargins>,
    pointsVisibilityState: State<Boolean>,
    pointsBoxState: State<BoxState>,
    hidePointsDeckState: State<Boolean>,
    shareButtonIsVisibleForBuffsState: State<Boolean>,
    onPointsBoxStateChanged: (BoxState) -> Unit,
    onPointsClickListener: (() -> Unit)? = null,
    refresh: State<Boolean>,
    isDraggable: Boolean,
    onDragged: ((
        dragAmount: Offset,
        itemSize: IntSize,
        containerWidth: Float,
        containerHeight: Float
    ) -> Unit)? = null,
    onDragEnded: (() -> Unit)? = null,
    collapseScoreTray: (() -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?, title: String, horizontal: Boolean) -> Unit)? = null
) {
    val decorVisible by decorVisibilityState
    val notificationsUIState by notificationsViewModel.notificationsState.observeAsState(
        initial = NotificationsViewModel.NotificationUiState(NotificationsState.NORMAL, true)
    )

    val layoutDirection = LocalContext.current.resources.configuration.layoutDirection
    val direction = if (layoutDirection == LayoutDirection.RTL) {
        LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
    } else {
        LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
    }

    val allowGamePoints =
        streamViewModel.streamConfig.map { it.config.allowGamePoints }.observeAsState()

    val reactionsEnabledFromSettings = settingsViewModel.settingsConfig.observeAsState().value?.userSettings?.isReactionsEnabled == true
    val reactionsConfig = streamViewModel.reactionsConfig.observeAsState().value
    val chatConfig = streamViewModel.chatConfig.observeAsState().value

    val navController = rememberNavController()
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        animationSpec = SwipeableDefaults.AnimationSpec,
        confirmStateChange = { true },
        skipHalfExpanded = true
    )
    val bottomSheetNavigator = remember { BottomSheetNavigator(sheetState) }
    navController.navigatorProvider.addNavigator(bottomSheetNavigator)

    Timber.v("Refreshed ${refresh.value}")

    val displayState = buffsViewModel.displayState.observeAsState()

    var routeToHandle: String? by remember { mutableStateOf(null) }

    val navigateToRoute: (route: String) -> Unit = { route ->
        try {
            onPointsBoxStateChanged(BoxState.Expanded)
            navController.navigate(route)
            routeToHandle = null
        } catch (ex: Exception) {
            routeToHandle = route
            BuffLogger.log(ex.stackTraceToString())
        }
    }

    val reactions = streamViewModel.reactions.observeAsState().value
    val reactionsMap = remember { mutableStateMapOf<ReactionUiModel, Long>() }
    reactions?.forEach { reaction ->
        LaunchedEffect(reaction.id) {
            reactionsMap[reaction] = System.currentTimeMillis()
        }
    }
    var reactionSelectorIsDisplayed by remember { mutableStateOf(false) }
    var chatIsDisplayed by remember { mutableStateOf(false) }
    LaunchedEffect(chatIsDisplayed) {
        BuffSdk.internalFacade.showChat(chatIsDisplayed)
    }
    var handledFirstVisibility by remember { mutableStateOf(false) }
    LaunchedEffect(chatConfig) {
        if (handledFirstVisibility.not() && chatConfig != null && !chatConfig.isInitial) {
            chatIsDisplayed = chatConfig.visible == true
            handledFirstVisibility = true
        }
    }
    Decorate(
        direction = direction,
    ) {
        val authViewModel: AuthViewModel = remember { component.getStreamScoped(streamId) }
        if (chatConfig?.enabled != true || authViewModel.isUserLoggedIn.value.not()) {
            chatIsDisplayed = false
        }
        val buffs = @Composable {
            Buffs(
                buffsViewModel = buffsViewModel,
                leaderBoardViewModel = leaderBoardViewModel,
                settingsViewModel = settingsViewModel,
                authViewModel = authViewModel,
                streamViewModel = streamViewModel,
                buffsContainerVisibilityState = buffsContainerVisibilityState,
                buffsMarginsState = buffsMarginsState,
                buffsHorizontalAlignmentState = buffsHorizontalAlignmentState,
                buffsVerticalAlignmentState = buffsVerticalAlignmentState,
                shareIsVisibleState = shareButtonIsVisibleForBuffsState,
                isSecondScreen = isSecondScreen,
                onSignInClicked = {
                    navigateToRoute.invoke(LeafScreen.CentralSignIn.createRoute())
                },
                onEmailEditRequested = {
                    navigateToRoute.invoke(Screen.Profile.route)
                },
                onFriendsPageRequested = {
                    navigateToRoute.invoke(Screen.Friends.route)
                },
                onLanguagesPageRequested = {
                    navigateToRoute.invoke(LeafScreen.Languages.createRoute(streamId))
                },
                onShareClicked = onShareClicked,
                onScreenshotCaptured = { bitmap, title ->
                    onScreenshotCaptured?.invoke(bitmap, title, true)
                }
            )
        }
        val reactionsComponent: @Composable BoxScope.() -> Unit = {
            Reactions(
                authViewModel = authViewModel,
                streamViewModel = streamViewModel,
                displaySelector = reactionSelectorIsDisplayed,
                reactionsEnabled = reactionsEnabledFromSettings,
                reactionsConfig = reactionsConfig,
                reactions = reactionsMap,
                onReactionRemove = { reactionsMap.remove(it) },
                onSignInClicked = { navigateToRoute.invoke(LeafScreen.CentralSignIn.createRoute()) },
                onReactionClicked = { streamViewModel.sendReaction(it) }
            ) { reactionSelectorIsDisplayed = !reactionSelectorIsDisplayed }
        }
        when {
            notificationsUIState.notificationsState != NotificationsState.NORMAL -> {
                if (notificationsUIState.showUI) {
                    Snooze(
                        notificationsViewModel = notificationsViewModel,
                        contentHorizontalAlignmentState = contentHorizontalAlignmentState,
                        decorMarginsState = decorMarginsState,
                    )
                }
            }
            isSecondScreen && decorVisible -> {
                val isAndroidPre12 = Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                val secondScreenBottomBarAndNavigation = @Composable {
                    SecondScreenBottomBarAndNavigation(
                        modifier = Modifier
                            .conditional(isAndroidPre12.not()) {
                                blur(radius = if (displayState.value?.buffCompiled != null) 5.dp else 0.dp)
                            },
                        component = component,
                        streamId = streamId,
                        navController = navController,
                        showLeaderboards = allowGamePoints.value ?: true,
                        bottomSheetNavigator = bottomSheetNavigator,
                        scoreViewModel = scoreViewModel,
                        allowGamePoints = allowGamePoints.value ?: true,
                        qrContent = qrContent,
                        onScreenshotCaptured = { bitmap, title ->
                            onScreenshotCaptured?.invoke(bitmap, title, false)
                        }
                    )
                }
                val blurOverlay = @Composable {
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .background(BuffTheme.colors.floatingPanel.mobileOverlay))
                }
                if (isAndroidPre12) {
                    val captureController = rememberCaptureController()
                    val coroutineScope = rememberCoroutineScope()
                    val context = LocalContext.current
                    var bitmapState by remember { mutableStateOf<Bitmap?>(value = null) }
                    LaunchedEffect(displayState.value?.buffCompiled) {
                        if (displayState.value?.buffCompiled != null) {
                            captureController.capture()
                        } else {
                            bitmapState = null
                        }
                    }
                    Capturable(
                        controller = captureController,
                        onCaptured = { bitmap, _ ->
                            if (bitmap != null) {
                                coroutineScope.launch(Dispatchers.Default) {
                                    bitmap.asAndroidBitmapOrNull()?.let {
                                        bitmapState = blurBitmap(
                                            it,
                                            context,
                                            blurRadius = 25F
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        secondScreenBottomBarAndNavigation.invoke()
                        bitmapState?.let {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) { detectTapGestures {} },
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = ""
                                )
                                blurOverlay()
                                reactionsComponent()
                                buffs()
                            }
                        }
                    }
                } else {
                    secondScreenBottomBarAndNavigation.invoke()
                    if (displayState.value?.buffCompiled != null) {
                        blurOverlay()
                    }
                    reactionsComponent()
                    buffs()
                }
            }
            decorVisible -> {
                reactionsComponent()
                if (!BuffSdk.isTvMode && !hidePointsDeckState.value) {
                    PointsAndBottomBarNavigation(
                        component = component,
                        streamId = streamId,
                        navController = navController,
                        bottomSheetNavigator = bottomSheetNavigator,
                        scoreViewModel = scoreViewModel,
                        groupViewModel = groupViewModel,
                        streamViewModel = streamViewModel,
                        contentHorizontalAlignmentState = contentHorizontalAlignmentState,
                        contentVerticalAlignmentState = contentVerticalAlignmentState,
                        decorMarginsState = decorMarginsState,
                        pointsVisibilityState = pointsVisibilityState,
                        pointsBoxState = pointsBoxState,
                        showLeaderboards = allowGamePoints.value ?: true,
                        onPointsClickListener = onPointsClickListener,
                        isDraggable = isDraggable,
                        onDragged = onDragged,
                        onDragEnded = onDragEnded,
                        routeToHandle = routeToHandle,
                        collapseScoreTray = collapseScoreTray,
                        onScreenshotCaptured = { bitmap, title ->
                            onScreenshotCaptured?.invoke(bitmap, title, true)
                        },
                        showReactionsButton = reactionsEnabledFromSettings && reactionsConfig?.enabled == true,
                        showChatButton = chatConfig?.enabled == true && authViewModel.isUserLoggedIn.value,
                        reactionIsSelected = reactionSelectorIsDisplayed,
                        chatIsSelected = chatIsDisplayed,
                        onReactionClicked = {
                            reactionSelectorIsDisplayed = !reactionSelectorIsDisplayed
                        },
                        onChatClicked = {
                            chatIsDisplayed = !chatIsDisplayed
                            streamViewModel.onChatWindowDisplayed(chatIsDisplayed)
                        }
                    )
                }
                buffs()
            }
        }
    }
}

private fun blurBitmap(bitmap: Bitmap, context: Context, blurRadius: Float = 10f): Bitmap {
    val renderScript = RenderScript.create(context)
    val bitmapAlloc = Allocation.createFromBitmap(renderScript, bitmap)
    ScriptIntrinsicBlur.create(renderScript, bitmapAlloc.element).apply {
        setRadius(blurRadius)
        setInput(bitmapAlloc)
        forEach(bitmapAlloc)
    }
    bitmapAlloc.copyTo(bitmap)
    renderScript.destroy()
    return bitmap
}

@Composable
private fun Decorate(
    direction: ProvidedValue<androidx.compose.ui.unit.LayoutDirection>,
    content: @Composable (BoxScope.() -> Unit),
) {
    CompositionLocalProvider(direction) {
        ProvideWindowInsets(windowInsetsAnimationsEnabled = true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(top = false),
                content = content,
            )
        }
    }
}

fun calculateRevealAnimation(
    horizontalAlignment: HorizontalAlignment,
    verticalAlignment: VerticalAlignment
): TransformOrigin {
    return TransformOrigin(
        pivotFractionX = if (horizontalAlignment == HorizontalAlignment.RIGHT) {
            1F
        } else {
            0F
        },
        pivotFractionY = if (verticalAlignment == VerticalAlignment.BOTTOM) {
            1F
        } else {
            0F
        },
    )
}