@file:OptIn(ExperimentalMaterialApi::class)

package com.buffup.sdk.ui.compose.buff.slider

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.*
import com.buffup.sdk.common.extensions.generateBuffBadges
import com.buffup.sdk.common.extensions.getBonusPointsBadge
import com.buffup.sdk.common.extensions.getHurryUpBadge
import com.buffup.sdk.common.extensions.getSignUpBadge
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import com.buffup.sdk.ui.buffs.data.SliderBuffCompiled
import com.buffup.sdk.ui.buffs.data.resultResolved
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.compose.animation.FloatProp
import com.buffup.sdk.ui.compose.animation.PropMeta
import com.buffup.sdk.ui.compose.animation.TargetPropMeta
import com.buffup.sdk.ui.compose.animation.TweenPropSpec
import com.buffup.sdk.ui.compose.buff.BoxWithCloseButton
import com.buffup.sdk.ui.compose.buff.common.*
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Dimens
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
internal fun SliderComponent(
    buffHorizontalAlignment: HorizontalAlignment,
    buff: SliderBuffCompiled,
    answers: List<BuffAnswerCompiled>,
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
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val transition = updateTransition(targetState = isExpanded, label = null)

    val collapsedProperties = generateProperties(
        buff = buff,
        expanded = isExpanded,
        dimens = BuffTheme.dimens
    )
    val expandedProperties = generateProperties(
        buff = buff,
        expanded = isExpanded,
        dimens = BuffTheme.dimensForExpandedBuff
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
            answers = answers,
            timer = timer,
            showTimerProgress = showTimerProgress,
            showTimerWarning = showTimerWarning,
            showCloseButton = showCloseButton,
            showShareButton = showShareButton,
            bonusPoints = bonusPoints,
            editable = editable,
            isLoggedIn = isLoggedIn,
            signUpMessage = signUpMessage,
            dismissState = dismissState,
            anchors = anchors,
            thresholds = thresholds,
            onCloseClick = onCloseClick,
            onSignUpClick = onSignUpClick,
            onAnswerSelectionChanged = onAnswerSelectionChanged,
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
    buff: SliderBuffCompiled,
    answers: List<BuffAnswerCompiled>,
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
                    answers = answers,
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
    buff: SliderBuffCompiled,
    answers: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    editable: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit
) {
    val buffCompiled = buff.compiled
    BoxWithCloseButton(
        showCloseButton = showCloseButton,
        onCloseClick = onCloseClick
    ) {
        Column(
            modifier = Modifier.padding(
                start = properties.horizontalPadding,
                end = properties.horizontalPadding,
                bottom = properties.horizontalPadding
            ),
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
                modifier = Modifier
                    .swipeable(
                        state = dismissState,
                        anchors = anchors,
                        orientation = Orientation.Horizontal,
                        thresholds = thresholds,
                        reverseDirection = isRTL()
                    ),
                properties = questionWithAuthorProperties,
                authorImageURL = buffCompiled.author?.imageUrl,
                authorName = buffCompiled.author?.text,
                question = buffCompiled.question.text,
            )
            Slider(
                properties = properties,
                buff = buff,
                answers = answers,
                onAnswerSelectionChanged = onAnswerSelectionChanged,
                enabled = showTimerProgress && editable
            )
        }
    }
}

@Composable
private fun Slider(
    properties: Properties,
    buff: SliderBuffCompiled,
    answers: List<BuffAnswerCompiled>,
    onAnswerSelectionChanged: (BuffAnswerCompiled) -> Unit,
    enabled: Boolean
) {
    val numberOfOptions = answers.size
    if (numberOfOptions < 2) return

    val optionSize = properties.cursorSize
    val answerBetweenSpace = calculateOptimalOptionSpaceBetween(
        properties, numberOfOptions, optionSize
    )

    var initialAnswerIndex = 0
    if (buff.metadata.buffStatus == BuffStatus.EXPIRED_REPORT) {
        initialAnswerIndex =
            answers.indexOf(answers.sortedBy { it.resultResolved?.totalVotes }.last())
    } else {
        when (numberOfOptions) {
            3 -> initialAnswerIndex = 1
            in 4..5 -> initialAnswerIndex = 2
        }
    }
    val swipeableState = rememberSwipeableState(initialAnswerIndex)
    val hasUserSwiped = remember { mutableStateOf(buff.metadata.buffStatus != BuffStatus.QUESTION) }
    var previousIndex by remember { mutableStateOf(0) }
    val hasSwiped by hasUserSwiped
    // Maps anchor points (in px) to states
    val anchors = mutableMapOf<Float, Int>()
    var startOfAnchor = 0.dp
    for (index in 0 until numberOfOptions) {
        val anchorPx = with(LocalDensity.current) { startOfAnchor.toPx() }
        anchors[anchorPx] = index
        startOfAnchor += answerBetweenSpace.plus(optionSize)
    }
    val swipeableStateOffset = swipeableState.offset.value
    val answerIndex = anchors.keys.minByOrNull { anchor ->
        (anchor - swipeableStateOffset).absoluteValue
    }?.let { anchors[it] } ?: 0
    val previousIndexValue = previousIndex
    previousIndex = answerIndex
    val answer = answers[answerIndex]
    val sliderWidth = if (answerIndex >= answers.lastIndex) properties.cardWidth
    else with(LocalDensity.current) { swipeableStateOffset.toDp() } + optionSize.times(0.5F)

    LaunchedEffect(swipeableState.currentValue) {
        if (hasSwiped) {
            onAnswerSelectionChanged(answer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = properties.sliderPaddingHorizontal)
            .swipeable(
                state = swipeableState,
                anchors = anchors,
                enabled = enabled,
                thresholds = { _, _ -> FractionalThreshold(0.5F) },
                orientation = Orientation.Horizontal,
                reverseDirection = isRTL()
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        val backgroundShape = RoundedCornerShape(20.dp)
        hasUserSwiped.value =
            hasUserSwiped.value || ((answerIndex > 0 || previousIndexValue != 0) && answerIndex != initialAnswerIndex)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(properties.sliderHeight)
                .background(
                    color = BuffTheme.colors.buff.slider.sliderBackdrop,
                    shape = backgroundShape,
                )
                .clip(backgroundShape),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .width(sliderWidth)
                    .fillMaxHeight()
                    .gradientBackground(gradient = BuffTheme.colors.buff.slider.sliderBackgroundGradient)
            )
        }
        Image(
            modifier = Modifier
                .offset { IntOffset(swipeableStateOffset.roundToInt(), 0) }
                .size(optionSize)
                .clip(CircleShape),
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(data = if (hasSwiped) answer.result.imageURL else null)
                    .apply(block = fun ImageRequest.Builder.() {
                        crossfade(true)
                        placeholder(R.drawable.sportbuff_ic_generic_answer)
                        error(R.drawable.sportbuff_ic_generic_answer)
                        transformations(CircleCropTransformation())
                    })
                    .build()
            ),
            contentDescription = "Answer image",
            contentScale = ContentScale.Crop,
        )
        ImageIconPlaceholder(
            modifier = Modifier
                .offset { IntOffset(swipeableStateOffset.roundToInt(), 0) }
                .size(optionSize)
                .clip(CircleShape),
            painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(data = if (hasSwiped) answer.result.imageURL else null)
                    .apply(block = fun ImageRequest.Builder.() {
                        crossfade(true)
                        transformations(CircleCropTransformation())
                    })
                    .build()
            ),
            contentDescription = "Answer image",
            contentScale = ContentScale.Crop,
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                backgroundColor = BuffTheme.colors.shades.white,
                elevation = 4.dp,
                content = {},
            )
        }
    }
    AnswerText(
        properties = properties,
        hasUserSwiped = hasUserSwiped,
        answer = answer,
    )
}

@Composable
private fun AnswerText(
    properties: Properties,
    hasUserSwiped: State<Boolean>,
    answer: BuffAnswerCompiled,
) {
    val transitionFraction = properties.reportAnswerTextTransition.value
    Box(
        contentAlignment = Alignment.Center,
    ) {
        if (answer.resultResolved != null) {
            AnswerLabelText(
                properties = properties,
                transitionFraction = transitionFraction,
            )
        }
        AnswerTextWithPercentage(
            properties = properties,
            transitionFraction = transitionFraction,
            hasUserSwiped = hasUserSwiped,
            answer = answer,
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnswerLabelText(
    properties: Properties,
    transitionFraction: Float,
) {
    val transitionVisible = transitionFraction >= properties.reportAnswerTextTransitionThreshold
    var isVisible by remember { mutableStateOf(transitionVisible) }
    isVisible = transitionVisible

    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(),
        exit = scaleOut(),
    ) {
        Text(
            modifier = Modifier
                .background(
                    color = BuffTheme.colors.buff.slider.sliderPill.background,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(4.dp),
            text = dynamicStringResource(id = R.string.emojiSlider_mostCommon),
            style = BuffTheme.typography.buff.caption.copy(
                color = BuffTheme.colors.buff.slider.sliderPill.text,
                fontSize = BuffTheme.textUnits.buffSliderTextFontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = BuffTheme.textUnits.buffSliderTextFontSize
                    .letterSpacingDense(times = 0.02F),
                lineHeight = BuffTheme.textUnits.buffSliderTextLineHeight,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnswerTextWithPercentage(
    properties: Properties,
    transitionFraction: Float,
    hasUserSwiped: State<Boolean>,
    answer: BuffAnswerCompiled,
) {
    val hasSwiped by hasUserSwiped
    val answerResult = answer.resultResolved
    val showResultPercentage = answerResult != null
    val rowPadding =
        if (showResultPercentage) arrayOf(8.dp, 2.dp, 2.dp, 2.dp)
        else arrayOf(8.dp, 4.dp, 8.dp, 4.dp)
    val textPaddingVertical = if (showResultPercentage) 4.dp else 0.dp
    val transitionVisible = transitionFraction <= properties.reportAnswerTextTransitionThreshold
    var isVisible by remember { mutableStateOf(transitionVisible) }
    isVisible = transitionVisible

    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(),
        exit = scaleOut(),
    ) {
        Row(
            modifier = Modifier
                .background(
                    color = BuffTheme.colors.buff.slider.sliderPill.background,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(
                    start = rowPadding[0],
                    top = rowPadding[1],
                    end = rowPadding[2],
                    bottom = rowPadding[3],
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.padding(vertical = textPaddingVertical),
                text = if (hasSwiped) answer.result.text
                else dynamicStringResource(id = R.string.emojiSlider_slideToPlay),
                style = BuffTheme.typography.buff.caption.copy(
                    color = BuffTheme.colors.buff.slider.sliderPill.text,
                    fontSize = BuffTheme.textUnits.buffSliderTextFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = BuffTheme.textUnits.buffSliderTextFontSize
                        .letterSpacingDense(times = 0.02F),
                    lineHeight = BuffTheme.textUnits.buffSliderTextLineHeight,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (showResultPercentage) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .wrapContentWidth()
                        .gradientBackground(
                            gradient = BuffTheme.colors.buff.slider.sliderBackgroundGradient,
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${answerResult?.percentage}%",
                        style = BuffTheme.typography.buff.caption.copy(
                            color = BuffTheme.colors.buff.slider.sliderPillPercentageText,
                            fontSize = BuffTheme.textUnits.buffSliderTextFontSize,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = BuffTheme.textUnits.buffSliderTextFontSize
                                .letterSpacingDense(times = 0.02F),
                            lineHeight = BuffTheme.textUnits.buffSliderTextLineHeight,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun calculateOptimalOptionSpaceBetween(
    properties: Properties,
    numberOfOptions: Int,
    optionSize: Dp,
): Dp {
    val numberOfSpaces = (numberOfOptions - 1).toFloat()
    val availableWidth = properties.sliderWidth - optionSize.times(numberOfOptions)
    return availableWidth / numberOfSpaces
}

@Suppress("RememberReturnType")
@Composable
private fun generateProperties(
    buff: SliderBuffCompiled,
    expanded: Boolean,
    dimens: Dimens
): Properties {
    val isExpiredReport = buff.metadata.buffStatus == BuffStatus.EXPIRED_REPORT
    val animate = buff.compiled.shouldAnimate
    val visible: MutableTransitionState<Boolean> = remember {
        MutableTransitionState(!animate).apply { targetState = true }
    }
    val durationQuestionAnim = integerResource(id = R.integer.animTime_questionCardTranslationX)
    val answerTextTransitionDuration: Int = integerResource(
        R.integer.animTime_sliderReportAnswerTextTransitionDuration
    )
    val cardWidth = buff.compiled.containerCardWidth.getValue(expanded)

    return Properties(
        density = LocalDensity.current,
        isVisible = visible,
        cardWidth = cardWidth,
        sliderPaddingHorizontal = dimens.sliderDimens.sliderPaddingHorizontal,
        horizontalPadding = dimens.generalDimens.padding,
        sliderHeight = dimens.sliderDimens.sliderHeight,
        cursorSize = dimens.sliderDimens.cursorSize,
        reportAnswerTextTransitionThreshold = 0.2F,
        reportAnswerTextTransition = PropMeta.conditional(
            baseValue = 0F,
            predicate = isExpiredReport,
        ) { baseValue ->
            TargetPropMeta.create(
                title = "AnswerTextTransition",
                initialValue = 1F,
                targetValue = baseValue,
                animationSpec = TweenPropSpec(
                    durationMillis = answerTextTransitionDuration,
                    delayMillis = durationQuestionAnim,
                ),
                initializer = FloatProp.default(),
            )
        },
    )
}

@Composable
private fun generateExpandableProperties(
    collapsedProperties: Properties,
    expandedProperties: Properties,
    transition: Transition<Boolean>
): Properties {
    val cardWidth by transition.animateExpandedDp(
        label = "cardWidth",
        collapsedValue = collapsedProperties.cardWidth,
        expandedValue = expandedProperties.cardWidth
    )
    val horizontalPadding by transition.animateExpandedDp(
        label = "horizontalPadding",
        collapsedValue = collapsedProperties.horizontalPadding,
        expandedValue = expandedProperties.horizontalPadding
    )
    val sliderPaddingHorizontal by transition.animateExpandedDp(
        label = "sliderPaddingHorizontal",
        collapsedValue = collapsedProperties.sliderPaddingHorizontal,
        expandedValue = expandedProperties.sliderPaddingHorizontal
    )
    val sliderWidth by transition.animateExpandedDp(
        label = "sliderWidth",
        collapsedValue = collapsedProperties.sliderWidth,
        expandedValue = expandedProperties.sliderWidth
    )
    val sliderHeight by transition.animateExpandedDp(
        label = "sliderHeight",
        collapsedValue = collapsedProperties.sliderHeight,
        expandedValue = expandedProperties.sliderHeight
    )
    val cursorSize by transition.animateExpandedDp(
        label = "cursorSize",
        collapsedValue = collapsedProperties.cursorSize,
        expandedValue = expandedProperties.cursorSize
    )
    return Properties(
        density = collapsedProperties.density,
        isVisible = collapsedProperties.isVisible,
        cardWidth = cardWidth,
        horizontalPadding = horizontalPadding,
        sliderPaddingHorizontal = sliderPaddingHorizontal,
        sliderWidth = sliderWidth,
        sliderHeight = sliderHeight,
        cursorSize = cursorSize,
        reportAnswerTextTransitionThreshold = collapsedProperties.reportAnswerTextTransitionThreshold,
        reportAnswerTextTransition = collapsedProperties.reportAnswerTextTransition
    )
}

private class Properties(
    val density: Density,
    val isVisible: MutableTransitionState<Boolean>,
    val cardWidth: Dp,
    val horizontalPadding: Dp,
    val sliderPaddingHorizontal: Dp,
    val sliderWidth: Dp = cardWidth - sliderPaddingHorizontal.times(2),
    val sliderHeight: Dp,
    val cursorSize: Dp,
    val reportAnswerTextTransitionThreshold: Float,
    val reportAnswerTextTransition: PropMeta<Float>,
)

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SliderComponentPreview() {
    ThemeWrapper {
        val buff = PreviewUtils.getSliderBuffCompiled()
        SliderComponent(
            buffHorizontalAlignment = HorizontalAlignment.LEFT,
            buff = buff,
            answers = buff.compiled.answers,
            timer = buff.defaultCountdownTimer(),
            showTimerProgress = true,
            showTimerWarning = false,
            showCloseButton = true,
            showShareButton = true,
            bonusPoints = 0,
            editable = true,
            isLoggedIn = true,
            signUpMessage = null,
            dismissState = DismissState(DismissValue.Default),
            anchors = mutableMapOf(),
            thresholds = { a, b -> FractionalThreshold(0F) },
            onAnswerSelectionChanged = {},
            onCloseClick = {},
            onSignUpClick = {}
        )
    }
}
