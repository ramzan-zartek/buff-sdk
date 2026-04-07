@file:OptIn(ExperimentalMaterialApi::class)

package com.buffup.sdk.ui.compose.buff.streamwinner

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.leaderboard.StandingType
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.buffs.data.StreamWinnerBuffCompiled
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.compose.buff.BoxWithCloseButton
import com.buffup.sdk.ui.compose.buff.common.*
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.asGradient

@Composable
internal fun StreamWinnersComponent(
    buffHorizontalAlignment: HorizontalAlignment,
    buff: StreamWinnerBuffCompiled,
    timer: Pair<Int, Int>?,
    isVip: Boolean,
    selectedLanguage: Language,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    isLoggedIn: Boolean,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onCloseClick: (Boolean) -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    val properties = generateProperties(buff = buff)
    val (enterTransition, exitTransition) = buffHorizontalAlignment.getAnimations(
        density = properties.density,
        measuredWidth = properties.cardWidth,
    ) ?: return
    AnimatedVisibility(
        visibleState = properties.isVisible,
        enter = enterTransition,
        exit = exitTransition,
    ) {
        AnimatedContent(
            properties = properties,
            buff = buff,
            timer = timer,
            isVip = isVip,
            selectedLanguage = selectedLanguage,
            showTimerProgress = showTimerProgress,
            showCloseButton = showCloseButton,
            showShareButton = showShareButton,
            dismissState = dismissState,
            anchors = anchors,
            isLoggedIn = isLoggedIn,
            thresholds = thresholds,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured
        ) {
            properties.isVisible.targetState = !it
            onCloseClick.invoke(it)
        }
    }
}

@Composable
@SuppressWarnings("MaximumLineLength")
private fun AnimatedContent(
    properties: Properties,
    buff: StreamWinnerBuffCompiled,
    timer: Pair<Int, Int>?,
    isVip: Boolean,
    selectedLanguage: Language,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    isLoggedIn: Boolean,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null,
    onCloseClick: (Boolean) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        InfoPill(
            badge = Badge(
                suffix = ColoredText(
                    text = dynamicStringResource(id = R.string.answer_winner),
                    color = if (isVip) {
                        BuffTheme.colors.streamWinners.vip.pill.text
                    } else {
                        BuffTheme.colors.streamWinners.default.pill.text
                    },
                ),
            ),
            backgroundColor = if (isVip) {
                BuffTheme.colors.streamWinners.vip.pill.background
            } else {
                BuffTheme.colors.streamWinners.default.pill.background
            }.asGradient()
        )
        Spacer(modifier = Modifier.height(3.dp))
        val cardBackground = sponsorBuffBackground { modifier, content ->
            GradientCard(
                modifier = modifier,
                content = content,
                shape = RoundedCornerShape(8.dp),
                backgroundGradient = if (isVip) {
                    BuffTheme.colors.streamWinners.vip.default.background
                } else {
                    BuffTheme.colors.streamWinners.default.default.background
                }
            )
        }
        val cardContent = @Composable {
            Column(
                modifier = Modifier
                    .width(properties.cardWidth)
                    .wrapContentHeight()
            ) {
                Row {
                    Content(
                        properties = properties,
                        buff = buff,
                        isVip = isVip,
                        timer = timer,
                        showTimerProgress = showTimerProgress,
                        showCloseButton = showCloseButton,
                        dismissState = dismissState,
                        anchors = anchors,
                        thresholds = thresholds,
                        onCloseClick = onCloseClick,
                    )
                }
                if (buff.compiled.isWinnerTileVisible &&
                    buff.compiled.selfRanking.standing !is StandingType.NotPresent && isLoggedIn
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(1.dp)
                                .fillMaxWidth()
                                .background(
                                    color = if (isVip) {
                                        BuffTheme.colors.streamWinners.vip.inverse
                                    } else {
                                        BuffTheme.colors.streamWinners.default.inverse
                                    }
                                )
                        )
                    }
                    CurrentUserRanking(
                        user = buff.compiled.selfRanking,
                        selectedLanguage = selectedLanguage,
                        isVip = isVip
                    )
                }
            }
        }
        SponsorBuff(
            sponsor = buff.compiled.sponsor,
            background = cardBackground,
            content = cardContent,
            shareButtonIsVisible = showShareButton,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun RowScope.Content(
    properties: Properties,
    buff: StreamWinnerBuffCompiled,
    isVip: Boolean,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onCloseClick: (Boolean) -> Unit,
) {
    val buffCompiled = buff.compiled
    BoxWithCloseButton(
        modifier = Modifier
            .swipeable(
                state = dismissState,
                anchors = anchors,
                orientation = Orientation.Horizontal,
                thresholds = thresholds,
                reverseDirection = isRTL()
            ),
        showCloseButton = showCloseButton,
        onCloseClick = onCloseClick
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            TimerProgressHeader(
                countdownTimer = timer ?: buff.defaultCountdownTimer(),
                totalTimeProgress = buff.timeToDisplay(),
                showTimerProgress = showTimerProgress,
                showCloseButton = showCloseButton,
                showWarningAllowed = buff.metadata.buffStatus == BuffStatus.QUESTION,
                properties = generateTimerProgressHeaderProperties(
                    BuffTheme.dimens,
                    BuffTheme.textUnits
                )
            )
            QuestionWithAuthor(
                contentAlignmentHorizontal = Alignment.CenterHorizontally,
                contentTextAlign = TextAlign.Center,
                authorImageURL = buffCompiled.author?.imageUrl,
                authorName = buffCompiled.author?.text,
                question = dynamicStringResource(R.string.streamWinners_hereAreWinnersOfTheStream, buffCompiled.leaderboardName),
                properties = generateQuestionWithAuthorProperties(
                    BuffTheme.dimens,
                    BuffTheme.textUnits
                )
            )
            Spacer(modifier = Modifier.height(20.dp))
            WinnerRankings(
                properties = properties,
                winners = buffCompiled.winnerRankings,
                isVip = isVip
            )
        }
    }
}

@Composable
private fun WinnerRankings(
    properties: Properties,
    winners: List<StandingUser>,
    isVip: Boolean
) {
    val rankingComponent = @Composable { index: Int, modifier: Modifier ->
        winners.getOrNull(index)?.let { winner ->
            UserRanking(
                modifier = modifier.padding(top = 7.dp, bottom = 14.dp),
                property = properties.winners[index],
                user = winner,
                isVip = isVip
            )
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val childModifier = Modifier.weight(1F)
        rankingComponent(1, childModifier)
        rankingComponent(0, childModifier)
        rankingComponent(2, childModifier)
    }
}

@Composable
private fun CurrentUserRanking(
    selectedLanguage: Language,
    user: StandingUser,
    isVip: Boolean
) {
    Column(
        modifier = Modifier
            .wrapContentSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val description = when (user.standing) {
            is StandingType.Percentile -> {
                dynamicStringResource(
                    R.string.streamWinners_youFinishedPercentage,
                    user.standing.position.toString()
                )
            }
            else -> {
                dynamicStringResource(
                    R.string.streamWinners_youFinished,
                    user.rankWithSuffix(selectedLanguage) + " \uD83D\uDC4D"
                )
            }
        }
        Text(
            text = description,
            maxLines = 3,
            style = BuffTheme.typography.buff.caption.copy(
                color = if (isVip) {
                    BuffTheme.colors.streamWinners.vip.default.text
                } else {
                    BuffTheme.colors.streamWinners.default.default.text
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = BuffTheme.colors.shades.white,
                        shape = CircleShape
                    ),
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(LocalContext.current)
                        .data(data = user.avatarURL)
                        .apply(block = fun ImageRequest.Builder.() {
                            placeholder(R.drawable.sportbuff_ic_user_avatar)
                            error(R.drawable.sportbuff_ic_user_avatar)
                            transformations(CircleCropTransformation())
                        })
                        .build()
                ),
                contentScale = ContentScale.Crop,
                contentDescription = "User avatar",
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                modifier = Modifier.wrapContentWidth(),
                text = user.displayName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = BuffTheme.typography.buff.caption.copy(
                    color = if (isVip) {
                        BuffTheme.colors.streamWinners.vip.default.text
                    } else {
                        BuffTheme.colors.streamWinners.default.default.text
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.weight(1F))
            Box(
                modifier = Modifier
                    .height(20.dp)
                    .wrapContentWidth()
                    .background(color = BuffTheme.colors.streamWinners.vip.label.background, shape = RoundedCornerShape(10.dp))
                    .border(border = BorderStroke(1.dp, BuffTheme.colors.shades.white), shape = RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = Modifier.wrapContentWidth(),
                    text = dynamicStringResource(R.string.streamWinners_pointsFormat, user.points),
                    maxLines = 1,
                    style = BuffTheme.typography.buff.caption.copy(
                        color = BuffTheme.colors.streamWinners.vip.label.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Center
                    ),
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun UserRanking(
    modifier: Modifier = Modifier,
    contentArrangement: Arrangement.Vertical = Arrangement.Center,
    property: RankingProperty,
    user: StandingUser,
    isVip: Boolean
) {
    val imageZIndex = 1F
    val imageSize = if (user.rank == 1) 72.dp else 58.dp
    val imageContainerHeight = imageSize + if (property.ribbonResId == null) 0.dp else 8.dp
    Column(
        modifier = modifier.wrapContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = contentArrangement,
    ) {
        Box(
            modifier = Modifier.height(imageContainerHeight),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier
                    .size(imageSize)
                    .clip(CircleShape)
                    .border(
                        width = property.borderWidth,
                        brush = Brush.verticalGradient(colors = property.borderGradientColors),
                        shape = CircleShape
                    )
                    .zIndex(zIndex = imageZIndex)
                    .align(Alignment.TopCenter),
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(LocalContext.current)
                        .data(data = user.avatarURL)
                        .apply(block = fun ImageRequest.Builder.() {
                            placeholder(R.drawable.sportbuff_ic_user_avatar)
                            error(R.drawable.sportbuff_ic_user_avatar)
                            transformations(CircleCropTransformation())
                        })
                        .build()
                ),
                contentScale = ContentScale.Crop,
                contentDescription = "User avatar",
            )
            RibbonBadge(
                baseZIndex = imageZIndex,
                property = property,
            )
        }
        Text(
            modifier = Modifier.wrapContentSize(),
            text = user.displayName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = BuffTheme.typography.buff.caption.copy(
                color = if (isVip) {
                    BuffTheme.colors.streamWinners.vip.default.text
                } else {
                    BuffTheme.colors.streamWinners.default.default.text
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .height(20.dp)
                .wrapContentWidth()
                .background(
                    color = BuffTheme.colors.streamWinners.vip.label.background,
                    shape = RoundedCornerShape(10.dp)
                )
                .border(border = BorderStroke(1.dp, property.borderGradientColors[0]), shape = RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                modifier = Modifier.wrapContentWidth(),
                text = dynamicStringResource(R.string.streamWinners_pointsFormat, user.points),
                maxLines = 1,
                style = BuffTheme.typography.buff.caption.copy(
                    color = BuffTheme.colors.streamWinners.vip.label.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center
                ),
            )
        }
    }
}

@Composable
private fun BoxScope.RibbonBadge(
    baseZIndex: Float,
    property: RankingProperty,
) {
    val ribbonResId = property.ribbonResId ?: return
    val ribbonZIndex = baseZIndex + 0.1F
    Image(
        modifier = Modifier
            .zIndex(zIndex = ribbonZIndex)
            .align(Alignment.BottomCenter),
        painter = painterResource(id = ribbonResId),
        contentScale = ContentScale.FillHeight,
        contentDescription = "Rank badge",
    )
}

@Suppress("RememberReturnType")
@Composable
private fun generateProperties(
    buff: StreamWinnerBuffCompiled,
): Properties {
    val animate = true
    val visible: MutableTransitionState<Boolean> = remember {
        MutableTransitionState(!animate).apply { targetState = true }
    }
    return Properties(
        density = LocalDensity.current,
        isVisible = visible,
        cardWidth = buff.compiled.containerCardWidth,
        winners = listOf(
            RankingProperty(
                borderWidth = 3.dp,
                borderGradientColors = listOf(Color(0xFFFFEC86), Color(0xFFFFB802)),
                ribbonResId = R.drawable.sportbuff_ic_ribbon_stream_winner_gold,
            ),
            RankingProperty(
                borderWidth = 3.dp,
                borderGradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFB1B1B1)),
                ribbonResId = R.drawable.sportbuff_ic_ribbon_stream_winner_silver,
            ),
            RankingProperty(
                borderWidth = 3.dp,
                borderGradientColors = listOf(Color(0xFFB9802C), Color(0xFF7D4D05)),
                ribbonResId = R.drawable.sportbuff_ic_ribbon_stream_winner_bronze,
            ),
        ),
        self = RankingProperty(
            borderWidth = 2.dp,
            borderGradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
            ribbonResId = null,
        )
    )
}

private class RankingProperty(
    val borderWidth: Dp,
    val borderGradientColors: List<Color>,
    @DrawableRes val ribbonResId: Int?,
)

private class Properties(
    val density: Density,
    var isVisible: MutableTransitionState<Boolean>,
    val cardWidth: Dp,
    val winners: List<RankingProperty>,
    val self: RankingProperty,
)

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StreamWinnerPreview() {
    ThemeWrapper {
        val buff = PreviewUtils.getStreamWinnerCompiled()
        StreamWinnersComponent(
            buffHorizontalAlignment = HorizontalAlignment.LEFT,
            buff = buff,
            timer = buff.defaultCountdownTimer(),
            isVip = false,
            showTimerProgress = true,
            showCloseButton = true,
            showShareButton = true,
            dismissState = DismissState(DismissValue.Default),
            anchors = mutableMapOf(),
            isLoggedIn = true,
            thresholds = { a, b -> FractionalThreshold(0F) },
            onCloseClick = {},
            selectedLanguage = Constants.Language.Fallback
        )
    }
}
