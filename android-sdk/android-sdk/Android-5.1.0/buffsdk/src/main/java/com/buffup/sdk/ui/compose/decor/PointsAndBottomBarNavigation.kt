package com.buffup.sdk.ui.compose.decor

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.IntSize
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavHostController
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.isRTL
import com.buffup.sdk.ui.compose.score.PointsDeck
import com.buffup.sdk.ui.compose.topContainer.BottomBarNavigation
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.google.accompanist.navigation.material.BottomSheetNavigator
import com.google.accompanist.navigation.material.ExperimentalMaterialNavigationApi
import dev.shreyaspatil.capturable.Capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import org.koin.core.component.KoinComponent

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterialNavigationApi::class)
@Composable
internal fun BoxScope.PointsAndBottomBarNavigation(
    component: KoinComponent,
    streamId: String,
    navController: NavHostController,
    bottomSheetNavigator: BottomSheetNavigator,
    scoreViewModel: ScoreViewModel,
    groupViewModel: GroupViewModel,
    streamViewModel: StreamViewModel,
    contentHorizontalAlignmentState: State<HorizontalAlignment>,
    contentVerticalAlignmentState: State<VerticalAlignment>,
    decorMarginsState: State<PercentageMargins>,
    pointsVisibilityState: State<Boolean>,
    pointsBoxState: State<BoxState>,
    showLeaderboards: Boolean,
    showReactionsButton: Boolean,
    showChatButton: Boolean,
    reactionIsSelected: Boolean,
    chatIsSelected: Boolean,
    onReactionClicked: () -> Unit,
    onChatClicked: () -> Unit,
    onPointsClickListener: (() -> Unit)? = null,
    isDraggable: Boolean,
    onDragged: ((
        dragAmount: Offset,
        itemSize: IntSize,
        containerWidth: Float,
        containerHeight: Float
    ) -> Unit)? = null,
    onDragEnded: (() -> Unit)? = null,
    routeToHandle: String? = null,
    collapseScoreTray: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?, title: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val decorMargins by decorMarginsState
    val contentHorizontalAlignmentValue by contentHorizontalAlignmentState
    val contentVerticalAlignment by contentVerticalAlignmentState
    val contentHorizontalAlignment =
        if (isRTL()) contentHorizontalAlignmentValue.reverse() else contentHorizontalAlignmentValue
    val circularReveal =
        calculateRevealAnimation(contentHorizontalAlignment, contentVerticalAlignment)
    val containerMaxWidth = remember { mutableStateOf(0F) }
    val containerMaxHeight = remember { mutableStateOf(0F) }
    val captureController = rememberCaptureController()
    LaunchedEffect(Unit) {
        groupViewModel.init()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
    ) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
        ) {
            containerMaxWidth.value = LocalDensity.current.run {
                this@BoxWithConstraints.maxWidth.toPx()
            }
            containerMaxHeight.value = LocalDensity.current.run {
                this@BoxWithConstraints.maxHeight.toPx()
            }
            val padding: DpMargins = decorMargins.dp(
                horizontalAlignment = contentHorizontalAlignment,
                verticalAlignment = contentVerticalAlignment,
                containerWidth = containerMaxWidth.value,
                containerHeight = containerMaxHeight.value
            )
            val (scoreTrayRef, leaderboardRef) = createRefs()
            val pointsVisible by pointsVisibilityState
            val pointsBox by pointsBoxState
            AnimatedPointsDeck(
                modifier = Modifier
                    .constrainAs(scoreTrayRef) {
                        if (contentVerticalAlignment == VerticalAlignment.BOTTOM) {
                            bottom.linkTo(parent.bottom, padding.bottom)
                        } else {
                            top.linkTo(parent.top, padding.top)
                        }
                        if (contentHorizontalAlignment == HorizontalAlignment.RIGHT) {
                            end.linkTo(parent.end, padding.end)
                        } else {
                            start.linkTo(parent.start, padding.start)
                        }
                    }
                    .conditional(isDraggable) {
                        pointerInput(scoreTrayRef) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragged?.invoke(
                                        dragAmount,
                                        this.size,
                                        containerMaxWidth.value,
                                        containerMaxHeight.value,
                                    )
                                }, onDragEnd = {
                                    onDragEnded?.invoke()
                                }
                            )
                        }
                    },
                pointsVisible = pointsVisible,
                circularReveal = circularReveal,
                scoreViewModel = scoreViewModel,
                streamViewModel = streamViewModel,
                boxState = pointsBox,
                onPointsClickListener = onPointsClickListener,
                roundTopCorners = contentVerticalAlignment == VerticalAlignment.TOP,
                showReactionsButton = showReactionsButton,
                showChatButton = showChatButton,
                reactionIsSelected = reactionIsSelected,
                chatIsSelected = chatIsSelected,
                onReactionClicked = onReactionClicked,
                onChatClicked = onChatClicked
            )
            Capturable(
                controller = captureController,
                onCaptured = { bitmap, _ ->
                    onScreenshotCaptured?.invoke(
                        bitmap?.asAndroidBitmap(),
                        context.getDynamicString(R.string.socialShare_topTheLeague)
                    )
                },
                modifier = Modifier
                    .constrainAs(leaderboardRef) {
                        if (contentVerticalAlignment == VerticalAlignment.BOTTOM) {
                            bottom.linkTo(scoreTrayRef.top)
                        } else {
                            top.linkTo(scoreTrayRef.bottom)
                        }
                        if (contentHorizontalAlignment == HorizontalAlignment.RIGHT) {
                            end.linkTo(scoreTrayRef.end)
                        } else {
                            start.linkTo(scoreTrayRef.start)
                        }
                    }
            ) {
                AnimatedBottomBarNavigation(
                    visible = pointsBox == BoxState.Expanded,
                    circularReveal = circularReveal,
                    streamId = streamId,
                    component = component,
                    navController = navController,
                    bottomSheetNavigator = bottomSheetNavigator,
                    contentHorizontalAlignment = contentHorizontalAlignment,
                    contentVerticalAlignment = contentVerticalAlignment,
                    routeToHandle = routeToHandle,
                    collapseScoreTray = collapseScoreTray,
                    showLeaderboards = showLeaderboards,
                    onShareClicked = {
                        captureController.capture()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedPointsDeck(
    modifier: Modifier,
    pointsVisible: Boolean,
    circularReveal: TransformOrigin,
    scoreViewModel: ScoreViewModel,
    streamViewModel: StreamViewModel,
    boxState: BoxState,
    onPointsClickListener: (() -> Unit)?,
    roundTopCorners: Boolean,
    showReactionsButton: Boolean,
    showChatButton: Boolean,
    reactionIsSelected: Boolean,
    chatIsSelected: Boolean,
    onReactionClicked: () -> Unit,
    onChatClicked: () -> Unit
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = pointsVisible,
        enter = scaleIn(transformOrigin = circularReveal),
        exit = scaleOut(transformOrigin = circularReveal),
    ) {
        PointsDeck(
            modifier = Modifier,
            viewModel = scoreViewModel,
            streamViewModel = streamViewModel,
            boxState = boxState,
            onPointsClickListener = onPointsClickListener,
            roundTopCorners = roundTopCorners,
            showReactionsButton = showReactionsButton,
            showChatButton = showChatButton,
            reactionIsSelected = reactionIsSelected,
            chatIsSelected = chatIsSelected,
            onReactionClicked = onReactionClicked,
            onChatClicked = onChatClicked
        )
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterialNavigationApi::class)
@Composable
private fun AnimatedBottomBarNavigation(
    modifier: Modifier = Modifier,
    visible: Boolean,
    circularReveal: TransformOrigin,
    streamId: String,
    component: KoinComponent,
    navController: NavHostController,
    showLeaderboards: Boolean,
    bottomSheetNavigator: BottomSheetNavigator,
    contentHorizontalAlignment: HorizontalAlignment,
    contentVerticalAlignment: VerticalAlignment,
    routeToHandle: String? = null,
    collapseScoreTray: (() -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier
            .width(dimensionResource(id = R.dimen.leader_board_container_width))
            .height(dimensionResource(id = R.dimen.leader_board_container_height)),
        enter = scaleIn(transformOrigin = circularReveal),
        exit = scaleOut(transformOrigin = circularReveal),
    ) {
        BottomBarNavigation(
            streamId = streamId,
            component = component,
            navController = navController,
            bottomSheetNavigator = bottomSheetNavigator,
            contentHorizontalAlignment = contentHorizontalAlignment,
            contentVerticalAlignment = contentVerticalAlignment,
            routeToHandle = routeToHandle,
            isSecondScreen = false,
            collapseScoreTray = collapseScoreTray,
            showLeaderboards = showLeaderboards,
            onShareClicked = onShareClicked
        )
    }
}