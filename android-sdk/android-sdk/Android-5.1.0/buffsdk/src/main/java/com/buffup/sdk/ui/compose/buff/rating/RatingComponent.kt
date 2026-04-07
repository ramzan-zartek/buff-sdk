@file:OptIn(ExperimentalMaterialApi::class)

package com.buffup.sdk.ui.compose.buff.rating

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.generateBuffBadges
import com.buffup.sdk.common.extensions.getBonusPointsBadge
import com.buffup.sdk.common.extensions.getHurryUpBadge
import com.buffup.sdk.common.extensions.getSignUpBadge
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import com.buffup.sdk.ui.buffs.data.RatingBuffCompiled
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.compose.buff.BoxWithCloseButton
import com.buffup.sdk.ui.compose.buff.common.*
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Dimens
import com.buffup.sdk.ui.theme.TextUnits
import com.buffup.sdk.ui.theme.asGradient
import kotlin.random.Random

@Composable
internal fun RatingComponent(
    buffHorizontalAlignment: HorizontalAlignment,
    buff: RatingBuffCompiled,
    ratings: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showTimerWarning: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    bonusPoints: Int?,
    editable: Boolean,
    isLoggedIn: Boolean,
    signUpMessage: String?,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }
    val transition = updateTransition(targetState = isExpanded, label = null)

    val collapsedProperties = generateProperties(
        buff = buff,
        expanded = false,
        dimens = BuffTheme.dimens,
        textUnits = BuffTheme.textUnits
    )
    val expandedProperties = generateProperties(
        buff = buff,
        expanded = true,
        dimens = BuffTheme.dimensForExpandedBuff,
        textUnits = BuffTheme.textUnitsForExpandedBuff
    )
    val collapsedQuestionWithAuthorProperties = generateQuestionWithAuthorProperties(
        dimens = BuffTheme.dimens,
        textUnits = BuffTheme.textUnits
    )
    val expandedQuestionWithAuthorProperties = generateQuestionWithAuthorProperties(
        dimens = BuffTheme.dimensForExpandedBuff,
        textUnits = BuffTheme.textUnitsForExpandedBuff
    )
    val collapsedTimerProgressHeaderProperties = generateTimerProgressHeaderProperties(
        dimens = BuffTheme.dimens,
        textUnits = BuffTheme.textUnits
    )
    val expandedTimerProgressHeaderProperties = generateTimerProgressHeaderProperties(
        dimens = BuffTheme.dimensForExpandedBuff,
        textUnits = BuffTheme.textUnitsForExpandedBuff
    )

    val properties = generateExpandableProperties(
        collapsedProperties = collapsedProperties,
        expandedProperties = expandedProperties,
        transition = transition
    )
    val questionWithAuthorProperties = generateExpandableQuestionWithAuthorProperties(
        collapsedProperties = collapsedQuestionWithAuthorProperties,
        expandedProperties = expandedQuestionWithAuthorProperties,
        transition = transition
    )
    val timerProgressHeaderProperties = generateExpandableTimerProgressHeaderProperties(
        collapsedProperties = collapsedTimerProgressHeaderProperties,
        expandedProperties = expandedTimerProgressHeaderProperties,
        transition = transition
    )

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
            modifier = Modifier.pinchToZoom({ isExpanded }, expandedProperties.cardWidth) {
                isExpanded = !isExpanded
            },
            properties = properties,
            questionWithAuthorProperties = questionWithAuthorProperties,
            timerProgressHeaderProperties = timerProgressHeaderProperties,
            buff = buff,
            ratings = ratings,
            timer = timer,
            showTimerProgress = showTimerProgress,
            showCloseButton = showCloseButton,
            showShareButton = showShareButton,
            isLoggedIn = isLoggedIn,
            signUpMessage = signUpMessage,
            bonusPoints = bonusPoints,
            showTimerWarning = showTimerWarning,
            editable = editable,
            dismissState = dismissState,
            anchors = anchors,
            thresholds = thresholds,
            onSignUpClick = onSignUpClick,
            onAnswerSelectionChanged = onAnswerSelectionChanged,
            onCloseClick = onCloseClick,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured
        )
    }
}

@Composable
private fun AnimatedContent(
    modifier: Modifier = Modifier,
    properties: Properties,
    questionWithAuthorProperties: QuestionWithAuthorProperties,
    timerProgressHeaderProperties: TimerProgressHeaderProperties,
    buff: RatingBuffCompiled,
    ratings: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    bonusPoints: Int?,
    showTimerWarning: Boolean,
    editable: Boolean,
    isLoggedIn: Boolean,
    signUpMessage: String?,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        val coroutineScope = rememberCoroutineScope()
        val badges = remember { mutableStateOf<List<Badge>>(emptyList()) }
        val bonusPointsBadge = getBonusPointsBadge(bonusPoints = bonusPoints)
        val signUpBadge = if (isLoggedIn) null else getSignUpBadge(signUpMessage = signUpMessage)
        val hurryUpBadge = if (showTimerWarning) getHurryUpBadge() else null
        LaunchedEffect(bonusPointsBadge, hurryUpBadge, signUpBadge) {
            generateBuffBadges(bonusPointsBadge, hurryUpBadge, signUpBadge, coroutineScope, badges, buff.compiled.headerBadges)
        }
        val cardBackground = sponsorBuffBackground { modifier, content ->
            GradientCard(
                modifier = modifier,
                content = content,
                backgroundGradient = BuffTheme.colors.buff.default.background
            )
        }
        val cardContent = @Composable {
            Box(
                modifier = Modifier
                    .width(properties.cardWidth)
                    .height(IntrinsicSize.Max),
                contentAlignment = Alignment.TopCenter,
            ) {
                Content(
                    properties = properties,
                    questionWithAuthorProperties = questionWithAuthorProperties,
                    timerProgressHeaderProperties = timerProgressHeaderProperties,
                    buff = buff,
                    ratings = ratings,
                    timer = timer,
                    showTimerProgress = showTimerProgress,
                    showCloseButton = showCloseButton,
                    editable = editable,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onAnswerSelectionChanged = onAnswerSelectionChanged,
                    onCloseClick = onCloseClick
                )
            }
        }
        SponsorBuff(
            sponsor = buff.compiled.sponsor,
            background = cardBackground,
            content = cardContent,
            badges = badges.value,
            shareButtonIsVisible = showShareButton,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured,
            onSignUpClick = onSignUpClick
        )
    }
}

@Composable
private fun Content(
    properties: Properties,
    questionWithAuthorProperties: QuestionWithAuthorProperties,
    timerProgressHeaderProperties: TimerProgressHeaderProperties,
    buff: RatingBuffCompiled,
    ratings: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    editable: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit,
) {
    val buffCompiled = buff.compiled
    BoxWithCloseButton(
        modifier = Modifier.swipeable(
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
                .padding(horizontal = properties.horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            TimerProgressHeader(
                properties = timerProgressHeaderProperties,
                countdownTimer = timer ?: buff.defaultCountdownTimer(),
                totalTimeProgress = buff.timeToDisplay(),
                showTimerProgress = showTimerProgress,
                showCloseButton = showCloseButton,
                showWarningAllowed = buff.metadata.buffStatus == BuffStatus.QUESTION
            )
            QuestionWithAuthor(
                properties = questionWithAuthorProperties,
                authorImageURL = buffCompiled.author?.imageUrl,
                authorName = buffCompiled.author?.text,
                question = buffCompiled.question.text,
            )
            StarRating(
                properties = properties,
                isInteractive = buffCompiled.isInteractive,
                ratings = ratings,
                averageRating = buffCompiled.averageRating,
                editable = editable,
                onAnswerSelectionChanged = onAnswerSelectionChanged,
            )
        }
    }
}

@Composable
private fun StarRating(
    properties: Properties,
    isInteractive: Boolean,
    ratings: List<BuffAnswerCompiled>,
    averageRating: Float?,
    editable: Boolean,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
) {
    val numberOfStars = ratings.size
    if (numberOfStars < 1) return
    val starSize = calculateOptimalOptionSize(properties, numberOfStars)
    var rating: Float by remember { mutableStateOf(value = averageRating ?: 0F) }
    if (averageRating != null && averageRating != rating) {
        rating = averageRating
    }
    val canBeEdited = editable && isInteractive

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = properties.starsMarginHorizontal,
                top = properties.starsMarginTop,
                end = properties.starsMarginHorizontal,
                bottom = properties.starsMarginBottom,
            ),
        contentAlignment = Alignment.Center,
    ) {
        StarRatingBar(
            value = rating,
            enabled = canBeEdited,
            numberOfStars = numberOfStars,
            filledGradient = BuffTheme.colors.buff.starRating.starBackground,
            unfilledGradient = BuffTheme.colors.buff.starRating.starBackdrop.asGradient(),
            starSize = starSize,
            marginBetweenStars = properties.starsMarginBetween,
            onValueChanged = { value ->
                rating = value
                val index = (value.toInt() - 1).coerceIn(range = 0..ratings.lastIndex)
                onAnswerSelectionChanged(ratings[index])
            }
        )
    }
    if (averageRating != null) {
        Text(
            text = dynamicStringResource(id = R.string.buff_averageRating, averageRating).replace(
                ".0",
                ""
            ),
            modifier = Modifier,
            style = BuffTheme.typography.buff.body.copy(
                color = BuffTheme.colors.buff.default.text,
                fontSize = properties.averageFontSize,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = properties.averageFontSize
                    .letterSpacingDense(times = 0.02F),
                lineHeight = BuffTheme.textUnits.buffTextLineHeight,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(properties.averageRatingMarginBottom))
    }
}

private fun calculateOptimalOptionSize(properties: Properties, numberOfOptions: Int): Dp {
    val numberOfSpaces = (numberOfOptions * 2) - 2
    val availableWidth = properties.sliderWidth -
            (properties.starsMarginBetween * numberOfSpaces)
    return availableWidth / numberOfOptions
}

@Suppress("RememberReturnType")
@Composable
private fun generateProperties(
    buff: RatingBuffCompiled,
    expanded: Boolean,
    dimens: Dimens,
    textUnits: TextUnits
): Properties {
    val ratingDimens = dimens.ratingDimens
    val animate = buff.compiled.shouldAnimate
    val visible: MutableTransitionState<Boolean> = remember {
        MutableTransitionState(!animate).apply { targetState = true }
    }
    val averageRatingVisible = buff.compiled.averageRating != null
    val cardWidth = buff.compiled.containerCardWidth.getValue(expanded)
    val sliderWidth = cardWidth
        .minus(ratingDimens.starsMarginHorizontal.times(2))
        .minus(dimens.generalDimens.padding.times(2))
    return Properties(
        density = LocalDensity.current,
        horizontalPadding = dimens.generalDimens.padding,
        isVisible = visible,
        cardWidth = cardWidth,
        sliderWidth = sliderWidth,
        starsMarginTop = if (averageRatingVisible) {
            ratingDimens.starsMarginTopWithAverage
        } else {
            ratingDimens.starsMarginTop
        },
        starsMarginBottom = if (averageRatingVisible) {
            ratingDimens.starsMarginBottomWithAverage
        } else {
            ratingDimens.starsMarginBottom
        },
        averageRatingMarginBottom = ratingDimens.averageRatingMarginBottom,
        starsMarginHorizontal = ratingDimens.starsMarginHorizontal,
        starsMarginBetween = ratingDimens.starsMarginBetween,
        averageFontSize = textUnits.ratingTextUnits.averageFontSize
    )
}

@Composable
private fun generateExpandableProperties(
    collapsedProperties: Properties,
    expandedProperties: Properties,
    transition: Transition<Boolean>
): Properties {
    val horizontalPadding by transition.animateExpandedDp(
        label = "horizontalPadding",
        collapsedValue = collapsedProperties.horizontalPadding,
        expandedValue = expandedProperties.horizontalPadding
    )
    val cardWidth by transition.animateExpandedDp(
        label = "cardWidth",
        collapsedValue = collapsedProperties.cardWidth,
        expandedValue = expandedProperties.cardWidth
    )
    val sliderWidth by transition.animateExpandedDp(
        label = "sliderWidth",
        collapsedValue = collapsedProperties.sliderWidth,
        expandedValue = expandedProperties.sliderWidth
    )
    val starsMarginTop by transition.animateExpandedDp(
        label = "starsMarginTop",
        collapsedValue = collapsedProperties.starsMarginTop,
        expandedValue = expandedProperties.starsMarginTop
    )
    val starsMarginBottom by transition.animateExpandedDp(
        label = "starsMarginBottom",
        collapsedValue = collapsedProperties.starsMarginBottom,
        expandedValue = expandedProperties.starsMarginBottom
    )
    val averageRatingMarginBottom by transition.animateExpandedDp(
        label = "averageRatingMarginBottom",
        collapsedValue = collapsedProperties.averageRatingMarginBottom,
        expandedValue = expandedProperties.averageRatingMarginBottom
    )
    val starsMarginHorizontal by transition.animateExpandedDp(
        label = "starsMarginHorizontal",
        collapsedValue = collapsedProperties.starsMarginHorizontal,
        expandedValue = expandedProperties.starsMarginHorizontal
    )
    val starsMarginBetween by transition.animateExpandedDp(
        label = "starsMarginBetween",
        collapsedValue = collapsedProperties.starsMarginBetween,
        expandedValue = expandedProperties.starsMarginBetween
    )
    val averageFontSize by transition.animateExpandedTextUnit(
        label = "averageFontSize",
        collapsedValue = collapsedProperties.averageFontSize,
        expandedValue = expandedProperties.averageFontSize,
    )
    return Properties(
        density = collapsedProperties.density,
        horizontalPadding = horizontalPadding,
        isVisible = collapsedProperties.isVisible,
        cardWidth = cardWidth,
        sliderWidth = sliderWidth,
        starsMarginTop = starsMarginTop,
        starsMarginBottom = starsMarginBottom,
        averageRatingMarginBottom = averageRatingMarginBottom,
        starsMarginHorizontal = starsMarginHorizontal,
        starsMarginBetween = starsMarginBetween,
        averageFontSize = averageFontSize.sp
    )
}

private class Properties(
    val density: Density,
    val horizontalPadding: Dp,
    val isVisible: MutableTransitionState<Boolean>,
    val cardWidth: Dp,
    val sliderWidth: Dp,
    val starsMarginTop: Dp,
    val starsMarginBottom: Dp,
    val averageRatingMarginBottom: Dp,
    val starsMarginHorizontal: Dp,
    val starsMarginBetween: Dp,
    val averageFontSize: TextUnit
)

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RatingComponentPreview() {
    ThemeWrapper {
        val buff = PreviewUtils.getRatingBuffCompiled()
        RatingComponent(
            buffHorizontalAlignment = HorizontalAlignment.LEFT,
            buff = buff,
            ratings = buff.compiled.ratings,
            timer = buff.defaultCountdownTimer(),
            showTimerProgress = Random.nextBoolean(),
            showTimerWarning = false,
            bonusPoints = null,
            editable = true,
            isLoggedIn = true,
            signUpMessage = null,
            showCloseButton = Random.nextBoolean(),
            showShareButton = true,
            dismissState = DismissState(DismissValue.Default),
            anchors = mutableMapOf(),
            thresholds = { a, b -> FractionalThreshold(0F) },
            onAnswerSelectionChanged = {},
            onCloseClick = {},
            onSignUpClick = {}
        )
    }
}
