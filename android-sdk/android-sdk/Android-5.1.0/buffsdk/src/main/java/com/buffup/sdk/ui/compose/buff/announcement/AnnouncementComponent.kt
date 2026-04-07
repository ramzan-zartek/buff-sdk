@file:OptIn(ExperimentalMaterialApi::class)

package com.buffup.sdk.ui.compose.buff.announcement

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.buffup.sdk.R
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.ui.buffs.data.AnnouncementBuffCompiled
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.compose.buff.BoxWithCloseButton
import com.buffup.sdk.ui.compose.buff.common.*
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.BuffTheme.dimens
import com.buffup.sdk.ui.theme.BuffTheme.dimensForExpandedBuff
import com.buffup.sdk.ui.theme.BuffTheme.textUnits
import com.buffup.sdk.ui.theme.BuffTheme.textUnitsForExpandedBuff
import com.buffup.sdk.ui.theme.Dimens
import com.buffup.sdk.ui.theme.TextUnits
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

@Composable
internal fun AnnouncementComponent(
    buffHorizontalAlignment: HorizontalAlignment,
    buff: AnnouncementBuffCompiled,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onCloseClick: (Boolean) -> Unit,
    onLinkClick: (String) -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    val collapsedProperties = generateProperties(
        buff = buff,
        expanded = false,
        dimens = dimens,
        textUnits = textUnits
    )
    val expandedProperties = generateProperties(
        buff = buff,
        expanded = true,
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

    var isExpanded by remember { mutableStateOf(false) }
    val transition = updateTransition(targetState = isExpanded, label = null)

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
            timer = timer,
            showTimerProgress = showTimerProgress,
            showCloseButton = showCloseButton,
            showShareButton = showShareButton,
            dismissState = dismissState,
            anchors = anchors,
            thresholds = thresholds,
            onCloseClick = onCloseClick,
            onLinkClick = onLinkClick,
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
    buff: AnnouncementBuffCompiled,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    showShareButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onCloseClick: (Boolean) -> Unit,
    onLinkClick: (String) -> Unit,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        val badges = mutableListOf<Badge>()
        buff.compiled.headerBadge?.takeIf { it.hasContent() }?.let { badge ->
        }
        buff.compiled.question.titleText?.let { title ->
            badges.add(
                Badge(
                    suffix = ColoredText(
                        text = title,
                        color = BuffTheme.colors.infoPill.default.text,
                    )
                )
            )
        }
        val cardBackground = sponsorBuffBackground { modifier, content ->
            GradientCard(
                modifier = modifier,
                content = content,
                backgroundGradient = BuffTheme.colors.buff.default.background
            )
        }
        val cardContent = @Composable {
            Row(
                modifier = Modifier
                    .width(properties.cardWidth.coerceAtMost(screenWidth.dp))
                    .height(IntrinsicSize.Max),
            ) {
                Content(
                    properties = properties,
                    questionWithAuthorProperties = questionWithAuthorProperties,
                    timerProgressHeaderProperties = timerProgressHeaderProperties,
                    buff = buff,
                    timer = timer,
                    showTimerProgress = showTimerProgress,
                    showCloseButton = showCloseButton,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onCloseClick = onCloseClick,
                    onLinkClick = onLinkClick,
                )
            }
        }

        var bannerContent: (@Composable (modifier: Modifier) -> Unit)? = null
        buff.compiled.bannerImageURL?.takeIf { it.isNotBlank() }?.let {
            bannerContent = {
                Banner(
                    modifier = it,
                    properties = properties,
                    buff = buff
                )
            }
        }
        SponsorBuff(
            sponsor = buff.compiled.sponsor,
            background = cardBackground,
            content = cardContent,
            badges = badges,
            bannerContent = bannerContent,
            bannerWidth = properties.bannerSize,
            shareButtonIsVisible = showShareButton,
            onScreenshotCaptured = onScreenshotCaptured,
            onShareClicked = onShareClicked
        )
    }
}

@Composable
private fun RowScope.Content(
    properties: Properties,
    questionWithAuthorProperties: QuestionWithAuthorProperties,
    timerProgressHeaderProperties: TimerProgressHeaderProperties,
    buff: AnnouncementBuffCompiled,
    timer: Pair<Int, Int>?,
    showTimerProgress: Boolean,
    showCloseButton: Boolean,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onCloseClick: (Boolean) -> Unit,
    onLinkClick: (String) -> Unit,
) {
    val buffCompiled = buff.compiled
    BoxWithCloseButton(
        modifier = Modifier
            .weight(weight = 1F)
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
                .fillMaxSize()
                .padding(
                    start = properties.padding,
                    end = properties.padding,
                    bottom = properties.padding
                ),
            horizontalAlignment = Alignment.Start,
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
                question = buffCompiled.question.text.trim(),
            )
            ActionButton(
                properties = properties,
                buff = buff,
                onLinkClick = onLinkClick,
            )
        }
    }
}

@Composable
private fun Banner(
    modifier: Modifier = Modifier,
    properties: Properties,
    buff: AnnouncementBuffCompiled,
) {
    val contentURL = buff.compiled.bannerImageURL?.takeIf { it.isNotBlank() } ?: return
    Image(
        modifier = modifier
            .width(properties.bannerSize)
            .defaultMinSize(minHeight = properties.bannerSize),
        painter = gifPainter(url = contentURL) {
            crossfade(true)
            placeholder(R.drawable.sportbuff_buffs_cards_answer_placeholder_bg)
        },
        contentScale = ContentScale.Crop,
        contentDescription = "Announcement banner image",
    )
}

@Composable
private fun ActionButton(
    properties: Properties,
    buff: AnnouncementBuffCompiled,
    onLinkClick: (String) -> Unit,
) {
    val buffCompiled = buff.compiled
    val actionText = buffCompiled.actionButtonTextLocalised?.trim()?.takeIf {
        it.isNotBlank()
    } ?: return
    Spacer(modifier = Modifier.height(properties.actionButtonMargin))
    Button(
        modifier = Modifier.fillMaxWidth(fraction = 1F),
        colors = BuffButtonDefaults.announcementButtonColors(),
        contentPadding = PaddingValues(
            horizontal = properties.actionButtonPaddingHorizontal,
            vertical = properties.actionButtonPaddingVertical,
        ),
        onClick = {
            buffCompiled.question.linkTarget?.let { url -> onLinkClick(url) }
        },
    ) {
        Text(
            text = actionText.trim().maxLength(limit = 80),
            style = BuffButtonDefaults.announcementButtonTextStyle().copy(
                fontSize = properties.actionButtonTextSize
            ),
            maxLines = 1,
        )
    }
}

@Suppress("RememberReturnType")
@Composable
private fun generateProperties(
    buff: AnnouncementBuffCompiled,
    expanded: Boolean,
    dimens: Dimens,
    textUnits: TextUnits
): Properties {
    val animate = true
    val visible: MutableTransitionState<Boolean> = remember {
        MutableTransitionState(!animate).apply { targetState = true }
    }
    return Properties(
        density = LocalDensity.current,
        isVisible = visible,
        cardWidth = buff.compiled.containerCardWidth.getValue(expanded),
        padding = dimens.generalDimens.padding,
        bannerSize = dimens.generalDimens.cardAdditionalTileWidth,
        actionButtonMargin = dimens.announcementDimens.actionButtonMargin,
        actionButtonPaddingHorizontal = dimens.announcementDimens.actionButtonPaddingHorizontal,
        actionButtonPaddingVertical = dimens.announcementDimens.actionButtonPaddingVertical,
        actionButtonTextSize = textUnits.announcementTextUnits.actionButtonTextSize
    )
}

@Suppress("RememberReturnType")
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
    val padding by transition.animateExpandedDp(
        label = "padding",
        collapsedValue = collapsedProperties.padding,
        expandedValue = expandedProperties.padding
    )
    val bannerSize by transition.animateExpandedDp(
        label = "bannerSize",
        collapsedValue = collapsedProperties.bannerSize,
        expandedValue = expandedProperties.bannerSize
    )
    val actionButtonMargin by transition.animateExpandedDp(
        label = "actionButtonMargin",
        collapsedValue = collapsedProperties.actionButtonMargin,
        expandedValue = expandedProperties.actionButtonMargin
    )
    val actionButtonPaddingHorizontal by transition.animateExpandedDp(
        label = "actionButtonPaddingHorizontal",
        collapsedValue = collapsedProperties.actionButtonPaddingHorizontal,
        expandedValue = expandedProperties.actionButtonPaddingHorizontal
    )
    val actionButtonPaddingVertical by transition.animateExpandedDp(
        label = "actionButtonPaddingVertical",
        collapsedValue = collapsedProperties.actionButtonPaddingVertical,
        expandedValue = expandedProperties.actionButtonPaddingVertical
    )
    val actionButtonTextSize by transition.animateExpandedTextUnit(
        label = "actionButtonTextSize",
        collapsedValue = collapsedProperties.actionButtonTextSize,
        expandedValue = expandedProperties.actionButtonTextSize
    )
    return Properties(
        density = collapsedProperties.density,
        isVisible = collapsedProperties.isVisible,
        cardWidth = cardWidth,
        padding = padding,
        bannerSize = bannerSize,
        actionButtonMargin = actionButtonMargin,
        actionButtonPaddingHorizontal = actionButtonPaddingHorizontal,
        actionButtonPaddingVertical = actionButtonPaddingVertical,
        actionButtonTextSize = actionButtonTextSize.sp
    )
}

private class Properties(
    val density: Density,
    val isVisible: MutableTransitionState<Boolean>,
    val cardWidth: Dp,
    val padding: Dp,
    val bannerSize: Dp,
    val actionButtonMargin: Dp,
    val actionButtonPaddingHorizontal: Dp,
    val actionButtonPaddingVertical: Dp,
    val actionButtonTextSize: TextUnit
)

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnnouncementComponentPreview() {
    ThemeWrapper {
        val buff = PreviewUtils.getAnnouncementBuffCompiled()
        AnnouncementComponent(
            buffHorizontalAlignment = HorizontalAlignment.LEFT,
            buff = buff,
            timer = buff.defaultCountdownTimer(),
            showTimerProgress = true,
            showCloseButton = true,
            dismissState = DismissState(DismissValue.Default),
            anchors = mutableMapOf(),
            thresholds = { a, b -> FractionalThreshold(0F) },
            onCloseClick = {},
            onLinkClick = {},
            showShareButton = true
        )
    }
}
