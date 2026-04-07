@file:OptIn(ExperimentalMaterialApi::class)

package com.buffup.sdk.ui.compose.buff.question

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.generateBuffBadges
import com.buffup.sdk.common.extensions.getBonusPointsBadge
import com.buffup.sdk.common.extensions.getHurryUpBadge
import com.buffup.sdk.common.extensions.getSignUpBadge
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.isGrid
import com.buffup.sdk.data.api.models.voteable.isHorizontal
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import com.buffup.sdk.ui.buffs.data.QuestionBuffCompiled
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.compose.buff.BoxWithCloseButton
import com.buffup.sdk.ui.compose.buff.common.*
import com.buffup.sdk.ui.compose.buff.common.card.AnswerCard
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.BuffTheme.dimens
import com.buffup.sdk.ui.theme.BuffTheme.dimensForExpandedBuff
import com.buffup.sdk.ui.theme.BuffTheme.textUnits
import com.buffup.sdk.ui.theme.BuffTheme.textUnitsForExpandedBuff
import com.buffup.sdk.ui.theme.Dimens
import com.buffup.sdk.ui.theme.TextUnits
import kotlin.random.Random

@Composable
internal fun QuestionComponent(
    buffHorizontalAlignment: HorizontalAlignment,
    buff: QuestionBuffCompiled,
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
    onAnswerClick: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }
    val transition = updateTransition(targetState = isExpanded, label = null)

    val collapsedProperties = generateProperties(
        buff = buff,
        dimens = dimens,
        textUnits = textUnits
    )
    val expandedProperties = generateProperties(
        buff = buff,
        dimens = dimensForExpandedBuff,
        textUnits = textUnitsForExpandedBuff
    )
    val collapsedQuestionWithAuthorProperties = generateQuestionWithAuthorProperties(
        dimens = dimens,
        textUnits = textUnits
    )
    val expandedQuestionWithAuthorProperties = generateQuestionWithAuthorProperties(
        dimens = dimensForExpandedBuff,
        textUnits = textUnitsForExpandedBuff
    )
    val collapsedTimerProgressHeaderProperties = generateTimerProgressHeaderProperties(
        dimens = dimens,
        textUnits = textUnits
    )
    val expandedTimerProgressHeaderProperties = generateTimerProgressHeaderProperties(
        dimens = dimensForExpandedBuff,
        textUnits = textUnitsForExpandedBuff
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
            Modifier.pinchToZoom({ isExpanded }, expandedProperties.cardWidth) {
                isExpanded = !isExpanded
            },
            properties = properties,
            questionWithAuthorProperties = questionWithAuthorProperties,
            timerProgressHeaderProperties = timerProgressHeaderProperties,
            buff = buff,
            answers = answers,
            timer = timer,
            bonusPoints = bonusPoints,
            editable = editable,
            showTimerProgress = showTimerProgress,
            showTimerWarning = showTimerWarning,
            showCloseButton = showCloseButton,
            showShareButton = showShareButton,
            isLoggedIn = isLoggedIn,
            signUpMessage = signUpMessage,
            dismissState = dismissState,
            anchors = anchors,
            thresholds = thresholds,
            onSignUpClick = onSignUpClick,
            onAnswerClick = onAnswerClick,
            onCloseClick = onCloseClick,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured
        )
    }
}

@Composable
private fun AnimatedVisibilityScope.AnimatedContent(
    modifier: Modifier,
    properties: Properties,
    questionWithAuthorProperties: QuestionWithAuthorProperties,
    timerProgressHeaderProperties: TimerProgressHeaderProperties,
    buff: QuestionBuffCompiled,
    answers: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    bonusPoints: Int?,
    editable: Boolean,
    showTimerProgress: Boolean,
    showTimerWarning: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    isLoggedIn: Boolean,
    signUpMessage: String?,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onSignUpClick: () -> Unit,
    onAnswerClick: (BuffAnswerCompiled) -> Unit,
    onCloseClick: (Boolean) -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    Column(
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
        val contentModifier = modifier
            .width(properties.cardWidth)
            .height(IntrinsicSize.Max)
        val cardBackground = sponsorBuffBackground(
            default = contentModifier,
        ) { modifier, content ->
            Box(
                modifier = modifier,
                contentAlignment = Alignment.TopCenter,
            ) {
                CardBackground(properties = properties)
                content()
            }
        }
        val cardContent = @Composable {
            Content(
                modifier = contentModifier,
                properties = properties,
                questionWithAuthorProperties = questionWithAuthorProperties,
                timerProgressHeaderProperties = timerProgressHeaderProperties,
                width = properties.cardWidth,
                buff = buff,
                answers = answers,
                timer = timer,
                showTimerProgress = showTimerProgress,
                editable = editable,
                dismissState = dismissState,
                anchors = anchors,
                thresholds = thresholds,
                showCloseButton = showCloseButton,
                onAnswerClick = onAnswerClick,
                onCloseClick = onCloseClick,
            )
        }
        SponsorBuff(
            sponsor = buff.compiled.sponsor,
            sponsorBottomMargin = properties.answerBoxPadding,
            badges = badges.value,
            background = cardBackground,
            shareButtonIsVisible = showShareButton,
            content = cardContent,
            onShareClicked = onShareClicked,
            onScreenshotCaptured = onScreenshotCaptured,
            onSignUpClick = onSignUpClick
        )
    }
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
    properties: Properties,
    questionWithAuthorProperties: QuestionWithAuthorProperties,
    timerProgressHeaderProperties: TimerProgressHeaderProperties,
    width: Dp,
    buff: QuestionBuffCompiled,
    answers: List<BuffAnswerCompiled>,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    editable: Boolean,
    showCloseButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onAnswerClick: (BuffAnswerCompiled) -> Unit,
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
            modifier = modifier.padding(horizontal = properties.horizontalPadding),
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
            Answers(
                properties = properties,
                answers = answers,
                width = width,
                editable = editable,
                layout = buff.attributes.layout,
                onAnswerClick = onAnswerClick
            )
        }
    }
}

@Composable
private fun Answers(
    properties: Properties,
    answers: List<BuffAnswerCompiled>,
    width: Dp,
    editable: Boolean,
    layout: Layout,
    onAnswerClick: (BuffAnswerCompiled) -> Unit
) {
    val questionAnimDuration: Int
    val answerRevealDuration: Int
    val answerFlipDuration: Int
    if (properties.shouldAnimate) {
        questionAnimDuration = integerResource(id = R.integer.animTime_questionCardTranslationX) +
                integerResource(id = R.integer.animTime_questionCardHeight)
        answerRevealDuration = integerResource(
            id = R.integer.animTime_questionOptionsReveal
        ) / answers.size
        answerFlipDuration = integerResource(
            id = R.integer.animTime_questionOptionsFlip
        ) / answers.size
    } else {
        questionAnimDuration = integerResource(id = R.integer.animTime_questionCardTranslationX)
        answerRevealDuration = 0
        answerFlipDuration = 0
    }

    @Composable
    fun InnerCard(index: Int, answer: BuffAnswerCompiled) = AnswerCard(
        position = index,
        answer = answer,
        questionAnimDuration = questionAnimDuration,
        answerRevealDuration = answerRevealDuration,
        answerFlipDuration = answerFlipDuration,
        editable = editable,
        layout = layout,
        containerWidth = width,
        tileWidthNormal = properties.tileWidthNormal,
        tileHeightNormal = properties.tileHeightNormal,
        tileFooterHeightNormal = properties.tileFooterHeightNormal,
        tileWidthHighlight = properties.tileWidthHighlight,
        tileHeightHighlight = properties.tileHeightHighlight,
        tileFooterHeightHighlight = properties.tileFooterHeightHighlight,
        cardStroke = properties.cardStroke,
        cardStrokeSelected = properties.cardStrokeSelected,
        buffAnswerTextFontSize = properties.buffAnswerTextFontSize,
        buffAnswerTextLineHeight = properties.buffAnswerTextLineHeight,
        buffAnswerFooterTextFontSize = properties.buffAnswerFooterTextFontSize,
        buffAnswerFooterTextLineHeight = properties.buffAnswerFooterTextLineHeight,
        gridTileFooterWidthNormal = properties.gridTileFooterWidthNormal,
        gridTileHeightHighlight = properties.gridTileHeightHighlight,
        footerTextTextSize = properties.footerTextTextSize,
        subtextFontSize = properties.subtextFontSize,
        footerImageSize = properties.footerImageSize,
        arrowIconSize = properties.arrowIconSize,
        onAnswerClick = onAnswerClick
    )

    if (layout.isHorizontal()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = properties.tileMarginVertical),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            answers.forEachIndexed { index, answer ->
                InnerCard(index = index, answer = answer)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = properties.tileMarginVertical),
        ) {
            for (index in answers.indices step 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .wrapContentSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InnerCard(index = index, answer = answers[index])
                        if (index + 1 < answers.size) {
                            InnerCard(index = index, answer = answers[index + 1])
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedVisibilityScope.CardBackground(properties: Properties) {
    val paddingBottom by transition.animateDp(
        label = "CardHeight",
        transitionSpec = {
            tween(
                durationMillis = integerResource(R.integer.animTime_questionCardHeight),
                delayMillis = integerResource(R.integer.animTime_questionCardTranslationX),
                easing = LinearEasing,
            )
        },
    ) { enterExitState ->
        when (enterExitState) {
            EnterExitState.PreEnter -> {
                properties.cardExpandableHeight - dimens.answerDimens.tileMarginVertical
            }
            EnterExitState.Visible -> properties.answerBoxPadding
            EnterExitState.PostExit -> 0.dp
        }
    }

    Box(modifier = Modifier.padding(bottom = paddingBottom)) {
        GradientCard(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxSize(),
            backgroundGradient = BuffTheme.colors.buff.default.background,
            content = {},
        )
    }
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
        expandedValue = expandedProperties.horizontalPadding,
    )
    val cardWidth by transition.animateExpandedDp(
        label = "cardWidth",
        collapsedValue = collapsedProperties.cardWidth,
        expandedValue = expandedProperties.cardWidth,
    )
    val cardExpandableHeight by transition.animateExpandedDp(
        label = "cardExpandableHeight",
        collapsedValue = collapsedProperties.cardExpandableHeight,
        expandedValue = expandedProperties.cardExpandableHeight,
    )
    val answerBoxPadding by transition.animateExpandedDp(
        label = "answerBoxPadding",
        collapsedValue = collapsedProperties.answerBoxPadding,
        expandedValue = expandedProperties.answerBoxPadding,
    )
    val tileMarginVertical by transition.animateExpandedDp(
        label = "tileMarginVertical",
        collapsedValue = collapsedProperties.tileMarginVertical,
        expandedValue = expandedProperties.tileMarginVertical,
    )
    val tileWidthNormal by transition.animateExpandedDp(
        label = "tileWidthNormal",
        collapsedValue = collapsedProperties.tileWidthNormal,
        expandedValue = expandedProperties.tileWidthNormal,
    )
    val tileHeightNormal by transition.animateExpandedDp(
        label = "tileHeightNormal",
        collapsedValue = collapsedProperties.tileHeightNormal,
        expandedValue = expandedProperties.tileHeightNormal,
    )
    val tileFooterHeightNormal by transition.animateExpandedDp(
        label = "tileFooterHeightNormal",
        collapsedValue = collapsedProperties.tileFooterHeightNormal,
        expandedValue = expandedProperties.tileFooterHeightNormal,
    )
    val tileWidthHighlight by transition.animateExpandedDp(
        label = "tileWidthHighlight",
        collapsedValue = collapsedProperties.tileWidthHighlight,
        expandedValue = expandedProperties.tileWidthHighlight,
    )
    val tileHeightHighlight by transition.animateExpandedDp(
        label = "tileHeightHighlight",
        collapsedValue = collapsedProperties.tileHeightHighlight,
        expandedValue = expandedProperties.tileHeightHighlight,
    )
    val tileFooterHeightHighlight by transition.animateExpandedDp(
        label = "tileFooterHeightHighlight",
        collapsedValue = collapsedProperties.tileFooterHeightHighlight,
        expandedValue = expandedProperties.tileFooterHeightHighlight,
    )
    val cardStroke by transition.animateExpandedDp(
        label = "cardStroke",
        collapsedValue = collapsedProperties.cardStroke,
        expandedValue = expandedProperties.cardStroke,
    )
    val cardStrokeSelected by transition.animateExpandedDp(
        label = "cardStrokeSelected",
        collapsedValue = collapsedProperties.cardStrokeSelected,
        expandedValue = expandedProperties.cardStrokeSelected,
    )
    val buffAnswerTextFontSize by transition.animateExpandedTextUnit(
        label = "buffAnswerTextFontSize",
        collapsedValue = collapsedProperties.buffAnswerTextFontSize,
        expandedValue = expandedProperties.buffAnswerTextFontSize,
    )
    val buffAnswerTextLineHeight by transition.animateExpandedTextUnit(
        label = "buffAnswerTextLineHeight",
        collapsedValue = collapsedProperties.buffAnswerTextLineHeight,
        expandedValue = expandedProperties.buffAnswerTextLineHeight,
    )
    val buffAnswerFooterTextFontSize by transition.animateExpandedTextUnit(
        label = "buffAnswerFooterTextFontSize",
        collapsedValue = collapsedProperties.buffAnswerFooterTextFontSize,
        expandedValue = expandedProperties.buffAnswerFooterTextFontSize,
    )
    val buffAnswerFooterTextLineHeight by transition.animateExpandedTextUnit(
        label = "buffAnswerFooterTextLineHeight",
        collapsedValue = collapsedProperties.buffAnswerFooterTextLineHeight,
        expandedValue = expandedProperties.buffAnswerFooterTextLineHeight
    )
    val gridTileFooterWidthNormal by transition.animateExpandedDp(
        label = "gridTileFooterWidthNormal",
        collapsedValue = collapsedProperties.gridTileFooterWidthNormal,
        expandedValue = expandedProperties.gridTileFooterWidthNormal,
    )
    val gridTileHeightHighlight by transition.animateExpandedDp(
        label = "gridTileHeightHighlight",
        collapsedValue = collapsedProperties.gridTileHeightHighlight,
        expandedValue = expandedProperties.gridTileHeightHighlight,
    )
    val footerTextTextSize by transition.animateExpandedTextUnit(
        label = "footerTextTextSize",
        collapsedValue = collapsedProperties.footerTextTextSize,
        expandedValue = expandedProperties.footerTextTextSize,
    )
    val subtextFontSize by transition.animateExpandedTextUnit(
        label = "subtextFontSize",
        collapsedValue = collapsedProperties.subtextFontSize,
        expandedValue = expandedProperties.subtextFontSize,
    )
    val footerImageSize by transition.animateExpandedSize(
        label = "footerImageSize",
        collapsedValue = collapsedProperties.footerImageSize,
        expandedValue = expandedProperties.footerImageSize,
    )
    val arrowIconSize by transition.animateExpandedSize(
        label = "arrowIconSize",
        collapsedValue = collapsedProperties.arrowIconSize,
        expandedValue = expandedProperties.arrowIconSize,
    )
    return Properties(
        density = collapsedProperties.density,
        horizontalPadding = horizontalPadding,
        shouldAnimate = collapsedProperties.shouldAnimate,
        isVisible = collapsedProperties.isVisible,
        cardWidth = cardWidth,
        cardExpandableHeight = cardExpandableHeight,
        answerBoxPadding = answerBoxPadding,
        tileMarginVertical = tileMarginVertical,
        tileWidthNormal = tileWidthNormal,
        tileHeightNormal = tileHeightNormal,
        tileFooterHeightNormal = tileFooterHeightNormal,
        tileWidthHighlight = tileWidthHighlight,
        tileHeightHighlight = tileHeightHighlight,
        tileFooterHeightHighlight = tileFooterHeightHighlight,
        cardStroke = cardStroke,
        cardStrokeSelected = cardStrokeSelected,
        buffAnswerTextFontSize = buffAnswerTextFontSize.sp,
        buffAnswerTextLineHeight = buffAnswerTextLineHeight.sp,
        buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize.sp,
        buffAnswerFooterTextLineHeight = buffAnswerFooterTextLineHeight.sp,
        gridTileFooterWidthNormal = gridTileFooterWidthNormal,
        gridTileHeightHighlight = gridTileHeightHighlight,
        footerTextTextSize = footerTextTextSize.sp,
        subtextFontSize = subtextFontSize.sp,
        footerImageSize = footerImageSize,
        arrowIconSize = arrowIconSize
    )
}

@Suppress("RememberReturnType")
@Composable
private fun generateProperties(
    buff: QuestionBuffCompiled,
    dimens: Dimens,
    textUnits: TextUnits
): Properties {
    val answerDimens = dimens.answerDimens
    val animate = buff.compiled.shouldAnimate
    val visible: MutableTransitionState<Boolean> = remember {
        MutableTransitionState(!animate).apply { targetState = true }
    }
    val cardHeight = if (buff.attributes.layout.isGrid()) {
        answerDimens.gridTileHeightNormal
    } else {
        answerDimens.tileHeightNormal
    }
    val answersBoxPadding = (cardHeight / 2) + answerDimens.tileMarginVertical

    val cardWidth = dimens.generalDimens.cardWidthNormal.takeIf {
        buff.attributes.layout.isHorizontal() && buff.data.answers.size <= 3
    } ?: dimens.generalDimens.cardWidthLarge
    return Properties(
        density = LocalDensity.current,
        horizontalPadding = dimens.generalDimens.padding,
        shouldAnimate = animate,
        isVisible = visible,
        cardWidth = cardWidth,
        cardExpandableHeight = answerDimens.tileHeightHighlight,
        answerBoxPadding = answersBoxPadding,
        tileMarginVertical = answerDimens.tileMarginVertical,
        tileWidthNormal = answerDimens.tileWidthNormal,
        tileHeightNormal = answerDimens.tileHeightNormal,
        tileFooterHeightNormal = answerDimens.tileFooterHeightNormal,
        tileWidthHighlight = answerDimens.tileWidthHighlight,
        tileHeightHighlight = answerDimens.tileHeightHighlight,
        tileFooterHeightHighlight = answerDimens.tileFooterHeightHighlight,
        cardStroke = answerDimens.cardStroke,
        cardStrokeSelected = answerDimens.cardStrokeSelected,
        buffAnswerTextFontSize = textUnits.buffAnswerTextFontSize,
        buffAnswerTextLineHeight = textUnits.buffAnswerTextLineHeight,
        buffAnswerFooterTextFontSize = textUnits.buffAnswerFooterTextFontSize,
        buffAnswerFooterTextLineHeight = textUnits.buffAnswerFooterTextLineHeight,
        gridTileFooterWidthNormal = dimens.answerDimens.gridTileFooterWidthNormal,
        gridTileHeightHighlight = dimens.answerDimens.gridTileHeightHighlight,
        footerTextTextSize = textUnits.buffAnswerFooterTextFontSize,
        subtextFontSize = textUnits.buffFooterSubtextFontSize,
        footerImageSize = dimens.answerDimens.footerImageSize,
        arrowIconSize = dimens.answerDimens.arrowIconSize
    )
}

private class Properties(
    val density: Density,
    val horizontalPadding: Dp,
    val shouldAnimate: Boolean,
    val isVisible: MutableTransitionState<Boolean>,
    val cardWidth: Dp,
    val cardExpandableHeight: Dp,
    val answerBoxPadding: Dp,
    val tileMarginVertical: Dp,
    val tileWidthNormal: Dp,
    val tileHeightNormal: Dp,
    val tileFooterHeightNormal: Dp,
    val tileWidthHighlight: Dp,
    val tileHeightHighlight: Dp,
    val tileFooterHeightHighlight: Dp,
    val cardStroke: Dp,
    val cardStrokeSelected: Dp,
    val buffAnswerTextFontSize: TextUnit,
    val buffAnswerTextLineHeight: TextUnit,
    val buffAnswerFooterTextFontSize: TextUnit,
    val buffAnswerFooterTextLineHeight: TextUnit,
    val gridTileFooterWidthNormal: Dp,
    val gridTileHeightHighlight: Dp,
    val footerTextTextSize: TextUnit,
    val subtextFontSize: TextUnit,
    val footerImageSize: androidx.compose.ui.geometry.Size,
    val arrowIconSize: androidx.compose.ui.geometry.Size
)

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PublishedQuestionPreview() {
    ThemeWrapper {
        val buff = PreviewUtils.getQuestionBuffCompiled()
        QuestionComponent(
            buffHorizontalAlignment = HorizontalAlignment.LEFT,
            buff = buff,
            answers = buff.compiled.answers,
            timer = buff.defaultCountdownTimer(),
            showTimerProgress = Random.nextBoolean(),
            showTimerWarning = false,
            showCloseButton = Random.nextBoolean(),
            showShareButton = true,
            bonusPoints = null,
            editable = true,
            isLoggedIn = true,
            signUpMessage = null,
            dismissState = DismissState(DismissValue.Default),
            anchors = mutableMapOf(),
            thresholds = { a, b -> FractionalThreshold(0F) },
            onAnswerClick = {},
            onCloseClick = {},
            onSignUpClick = {}
        )
    }
}
