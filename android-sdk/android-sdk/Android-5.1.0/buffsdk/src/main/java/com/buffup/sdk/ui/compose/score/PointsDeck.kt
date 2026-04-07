package com.buffup.sdk.ui.compose.score

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.map
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.RoundedCornersTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.decor.BoxState
import com.buffup.sdk.ui.compose.getPointsSuffix
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import kotlin.random.Random

@Composable
internal fun PointsDeck(
    modifier: Modifier = Modifier,
    viewModel: ScoreViewModel,
    streamViewModel: StreamViewModel,
    boxState: BoxState,
    roundTopCorners: Boolean,
    showReactionsButton: Boolean,
    showChatButton: Boolean,
    reactionIsSelected: Boolean,
    chatIsSelected: Boolean,
    onReactionClicked: () -> Unit,
    onChatClicked: () -> Unit,
    onPointsClickListener: (() -> Unit)? = null,
) {
    val authUserAccount by viewModel.userAccount.observeAsState()
    val points by viewModel.points.observeAsState()
    val allowGamePoints =
        streamViewModel.streamConfig.map { it.config.allowGamePoints }.observeAsState()
    val pointsToShow = if (allowGamePoints.value == true) {
        if (authUserAccount == null) {
            0
        } else {
            points
        }
    } else {
        null
    }
    PointsDeck(
        modifier = modifier,
        boxState = boxState,
        authUserAccount = authUserAccount,
        points = pointsToShow,
        pointsSuffix = pointsToShow?.getPointsSuffix(),
        roundTopCorners = roundTopCorners,
        onPointsClickListener = onPointsClickListener,
        showReactionsButton = showReactionsButton,
        showChatButton = showChatButton,
        reactionIsSelected = reactionIsSelected,
        chatIsSelected = chatIsSelected,
        onReactionClicked = onReactionClicked,
        onChatClicked = onChatClicked
    )
}

@Composable
private fun PointsDeck(
    modifier: Modifier = Modifier,
    boxState: BoxState,
    authUserAccount: AuthUserAccount?,
    points: Int?,
    pointsSuffix: String?,
    onPointsClickListener: (() -> Unit)? = null,
    roundTopCorners: Boolean,
    showReactionsButton: Boolean,
    showChatButton: Boolean,
    reactionIsSelected: Boolean,
    chatIsSelected: Boolean,
    onReactionClicked: () -> Unit,
    onChatClicked: () -> Unit
) {
    Content(
        modifier = modifier,
        boxState = boxState,
        authUserAccount = authUserAccount,
        points = points,
        pointsSuffix = pointsSuffix,
        roundTopCorners = roundTopCorners,
        onPointsClickListener = onPointsClickListener,
        showReactionsButton = showReactionsButton,
        showChatButton = showChatButton,
        reactionIsSelected = reactionIsSelected,
        chatIsSelected = chatIsSelected,
        onReactionClicked = onReactionClicked,
        onChatClicked = onChatClicked
    )
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
    boxState: BoxState,
    authUserAccount: AuthUserAccount?,
    points: Int?,
    pointsSuffix: String?,
    onPointsClickListener: (() -> Unit)? = null,
    roundTopCorners: Boolean,
    showReactionsButton: Boolean,
    showChatButton: Boolean,
    reactionIsSelected: Boolean,
    chatIsSelected: Boolean,
    onReactionClicked: () -> Unit,
    onChatClicked: () -> Unit
) {
    val backgroundShape: Shape = when (boxState) {
        BoxState.Collapsed -> RoundedCornerShape(4.dp)
        BoxState.Expanded -> RoundedCornerShape(
            topStart = if (roundTopCorners) 4.dp else 0.dp,
            topEnd = if (roundTopCorners) 4.dp else 0.dp,
            bottomStart = if (roundTopCorners) 0.dp else 4.dp,
            bottomEnd = if (roundTopCorners) 0.dp else 4.dp,
        )
    }
    val iconVisibility = remember { mutableStateOf((showChatButton && showReactionsButton).not()) }
    val transition = updateTransition(boxState, label = "PointsTransition")
    val iconRotationAngle by animateFloatAsState(
        targetValue = if (iconVisibility.value) 180f else 0f,
        animationSpec = tween(durationMillis = 300)
    )

    Box(
        modifier = modifier
            .gradientBackground(
                gradient = BuffTheme.colors.pointsDeck.background,
                shape = backgroundShape
            )
            .clip(backgroundShape)
            .clickable {
                onPointsClickListener?.invoke()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(min = 88.dp)
                .height(intrinsicSize = IntrinsicSize.Max)
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showReactionsButton && showChatButton) {
                Box(
                    modifier = Modifier.width(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier
                            .wrapContentSize()
                            .graphicsLayer {
                                rotationZ = iconRotationAngle
                            }
                            .clickable { iconVisibility.value = !iconVisibility.value },
                        painter = painterResource(id = R.drawable.sportbuff_ic_points_deck_icons_expand),
                        contentDescription = "Expand",
                        tint = BuffTheme.colors.button.primary.background
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            AnimatedVisibility(visible = iconVisibility.value) {
                if (showReactionsButton || showChatButton) {
                    Row(modifier = Modifier) {
                        if (showChatButton) {
                            PointDeckIcon(
                                modifier = Modifier.clickable { onChatClicked.invoke() },
                                selectedResId = R.drawable.sportbuff_ic_points_deck_chat_selected,
                                unselectedResId = R.drawable.sportbuff_ic_points_deck_chat_unselected,
                                selected = chatIsSelected
                            )
                            if (showReactionsButton) {
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }
                        if (showReactionsButton) {
                            PointDeckIcon(
                                modifier = Modifier.clickable { onReactionClicked.invoke() },
                                selectedResId = R.drawable.sportbuff_ic_points_deck_reactions_selected,
                                unselectedResId = R.drawable.sportbuff_ic_points_deck_reactions_unselected,
                                selected = reactionIsSelected
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.2F))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Avatar(authUserAccount = authUserAccount)
                    }
                } else {
                    Avatar(authUserAccount = authUserAccount)
                }
            }
            Points(points = points, pointsSuffix = pointsSuffix, transition = transition)
        }
    }
}

@Composable
private fun PointDeckIcon(modifier: Modifier = Modifier, selectedResId: Int, unselectedResId: Int, selected: Boolean) {
    val icon = if (selected) {
        selectedResId
    } else {
        unselectedResId
    }
    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(id = icon),
            contentDescription = "",
            tint = BuffTheme.colors.button.primary.background
        )
    }
}

@Composable
private fun Avatar(authUserAccount: AuthUserAccount?) {
    val accountPhotoRadius = 4.dp
    val accountPhotoRadiusPx = with(LocalDensity.current) { accountPhotoRadius.toPx() }
    Image(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(accountPhotoRadius)),
        painter = rememberAsyncImagePainter(
            ImageRequest.Builder(LocalContext.current)
                .data(data = authUserAccount?.avatarURL)
                .apply(block = fun ImageRequest.Builder.() {
                    crossfade(true)
                    placeholder(R.drawable.sportbuff_ic_user_avatar)
                    error(R.drawable.sportbuff_ic_user_avatar)
                    transformations(
                        RoundedCornersTransformation(
                            topLeft = accountPhotoRadiusPx,
                            topRight = accountPhotoRadiusPx,
                            bottomLeft = accountPhotoRadiusPx,
                            bottomRight = accountPhotoRadiusPx,
                        )
                    )
                })
                .build()
        ),
        contentDescription = authUserAccount?.displayName ?: "Avatar",
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun Points(
    points: Int?,
    pointsSuffix: String?,
    transition: Transition<BoxState>,
) {
    val chevronRotation by transition.animateFloat(label = "PointsChevron") { state ->
        when (state) {
            BoxState.Collapsed -> 180F
            BoxState.Expanded -> 0F
        }
    }
    if (points != null) {
        PointsIndicator(
            modifier = Modifier
                .widthIn(min = 38.dp)
                .padding(start = 8.dp, end = 12.dp),
            points = points,
            pointsSuffix = pointsSuffix
        )
    } else {
        Spacer(
            modifier = Modifier
                .widthIn(min = 38.dp)
                .padding(
                    start = 8.dp, end = 12.dp
                )
        )
    }
    Image(
        modifier = Modifier
            .fillMaxHeight(fraction = 0.9F)
            .aspectRatio(ratio = 1F, matchHeightConstraintsFirst = true)
            .background(
                color = BuffTheme.colors.button.expand.background,
                shape = RoundedCornerShape(size = 3.75.dp),
            )
            .rotate(chevronRotation),
        painter = painterResource(id = R.drawable.sportbuff_ic_chevron_up),
        contentScale = ContentScale.None,
        colorFilter = ColorFilter.tint(color = BuffTheme.colors.button.expand.text),
        contentDescription = "Expand scores",
    )
    Spacer(modifier = Modifier.size(4.dp))
}

@Composable
internal fun PointsIndicator(
    modifier: Modifier = Modifier,
    points: Int,
    pointsSuffix: String?,
    fontSize: TextUnit = 14.sp,
    suffixFontSize: TextUnit = 8.sp
) {
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            append(points.toString())
            if (!pointsSuffix.isNullOrBlank()) {
                withStyle(
                    style = SpanStyle(
                        baselineShift = BaselineShift.Superscript,
                        fontSize = suffixFontSize
                    )
                ) {
                    append(pointsSuffix)
                }
            }
        },
        style = BuffTheme.typography.sdk.heading.copy(
            color = BuffTheme.colors.pointsDeck.text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = fontSize.letterSpacingDense(times = 0.04F),
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
        ),
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun PointsChipPreview() {
    ThemeWrapper {
        val points = Random.nextInt(from = 0, until = 10_000)
        PointsDeck(
            boxState = BoxState.Collapsed,
            authUserAccount = PreviewUtils.getDummyUser(),
            points = points,
            pointsSuffix = points.getPointsSuffix(),
            roundTopCorners = false,
            showReactionsButton = false,
            showChatButton = false,
            reactionIsSelected = false,
            chatIsSelected = false,
            onReactionClicked = {},
            onChatClicked = {}
        )
    }
}
