package com.buffup.sdk.ui.compose.buff.common.card.horizontal

import androidx.compose.animation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.animation.DisappearingAnimatedVisibility
import com.buffup.sdk.ui.compose.animation.DisappearingVisibilityProps
import com.buffup.sdk.ui.compose.buff.common.IconPlaceholder
import com.buffup.sdk.ui.compose.buff.common.ImageIconPlaceholder
import com.buffup.sdk.ui.compose.buff.common.card.model.FooterData
import com.buffup.sdk.ui.compose.gifPainter
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
internal fun HorizontalBuff(
    imageUrl: String?,
    boxBackgroundColor: Color,
    text: String,
    textColor: Color,
    footerData: FooterData?,
    answerIsSelected: Boolean,
    answerResultTint: Color,
    contentAlpha: Float,
    cardWidth: Dp,
    footerHeight: Dp,
    buffAnswerTextFontSize: TextUnit,
    buffAnswerTextLineHeight: TextUnit
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Content(
            imageUrl = imageUrl,
            boxBackgroundColor = boxBackgroundColor,
            text = text,
            textColor = textColor,
            cardWidth = cardWidth,
            buffAnswerTextFontSize = buffAnswerTextFontSize,
            buffAnswerTextLineHeight = buffAnswerTextLineHeight,
            footer = {
                footerData?.let {
                    Footer(
                        modifier = Modifier,
                        footerData = it,
                        footerHeight = footerHeight
                    )
                }
            }
        )
        if (answerIsSelected) {
            Icon(
                modifier = Modifier.width(16.dp),
                painter = painterResource(R.drawable.sportbuff_ic_answer_pick_selection_indicator),
                tint = answerResultTint,
                contentDescription = "Indicates your choice",
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFD1D6DE).copy(alpha = 1f - contentAlpha))
        )
    }
}

@Composable
internal fun Content(
    modifier: Modifier = Modifier,
    cardWidth: Dp,
    imageUrl: String?,
    boxBackgroundColor: Color,
    text: String,
    textColor: Color,
    buffAnswerTextFontSize: TextUnit,
    buffAnswerTextLineHeight: TextUnit,
    footer: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CardMultiLayer(
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1F),
            backgroundColor = BuffTheme.colors.answerTile.body.background
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                ImageIconPlaceholder(
                    modifier = Modifier
                        .fillMaxWidth(fraction = 1F)
                        .height(height = cardWidth * 0.7F),
                    painter = gifPainter(url = imageUrl) {
                        crossfade(enable = true)
                    },
                    contentDescription = "Answer image",
                    contentScale = ContentScale.Crop,
                ) {
                    IconPlaceholder(
                        painter = painterResource(id = R.drawable.sportbuff_img_placeholder_answer),
                        contentDescription = null,
                        tint = BuffTheme.colors.answerTile.imagePlaceHolder,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = 1F)
                        .weight(weight = 1F)
                        .background(color = boxBackgroundColor)
                        .background(color = Color.White.copy(alpha = 0.12F)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(horizontal = 2.dp),
                        style = BuffTheme.typography.buff.body.copy(
                            color = textColor,
                            fontSize = buffAnswerTextFontSize,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = buffAnswerTextLineHeight,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        footer()
    }
}

@Composable
internal fun Footer(
    modifier: Modifier = Modifier,
    footerData: FooterData,
    footerHeight: Dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(footerHeight)
            .background(BuffTheme.colors.answerTile.default.background),
        contentAlignment = Alignment.Center,
    ) {
        footerData.getFooter()
    }
}

@Composable
internal fun StateTextPercentageFooter(
    textData: FooterData.TextData,
    percentageData: FooterData.PercentageData,
) {
    textData.getFooter()
    percentageData.getFooter()
}

@OptIn(ExperimentalTextApi::class)
@Composable
internal fun PercentageFooter(
    modifier: Modifier = Modifier,
    percentage: Int,
    percentageBackgroundColor: Color,
    percentageProgressColor: Gradient,
    percentageTextColor: Color,
    progressSlideIn: DisappearingVisibilityProps,
    buffAnswerFooterTextFontSize: TextUnit,
    liveStats: Boolean
) {
    val progressFraction = percentage / 100F
    var progress by remember {
        mutableStateOf(0F)
    }
    SideEffect {
        progress = progressFraction
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 2000,
            easing = LinearEasing
        )
    )

    val content = @Composable {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(percentageProgressColor.solid()),
            contentAlignment = Alignment.CenterStart,
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                backgroundColor = BuffTheme.colors.answerTile.default.background.copy(0.64F),
                color = percentageProgressColor.solid(),
                progress = animatedProgress,
            )
            if (liveStats) {
                AnimatedCounterPercentage(
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .align(Alignment.Center),
                    count = (progress * 100).roundToInt(),
                    style = BuffTheme.typography.buff.caption.copy(
                        color = percentageTextColor,
                        fontSize = buffAnswerFooterTextFontSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        )
                    )
                )
            } else {
                Text(
                    text = "${(progress * 100).roundToInt()}%",
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .align(Alignment.Center),
                    style = BuffTheme.typography.buff.caption.copy(
                        color = percentageTextColor,
                        fontSize = buffAnswerFooterTextFontSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
    if (!liveStats) {
        DisappearingAnimatedVisibility(
            modifier = modifier.fillMaxSize(),
            props = progressSlideIn,
            enter = slideInVertically(
                animationSpec = progressSlideIn.enterAnimationSpec,
                initialOffsetY = { it },
            ),
            exit = slideOutVertically(
                animationSpec = progressSlideIn.exitAnimationSpec,
                targetOffsetY = { -it },
            ),
        ) {
            content()
        }
    } else {
        content()
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
internal fun StateTextFooter(
    modifier: Modifier = Modifier,
    text: String?,
    subText: String?,
    textSlideIn: DisappearingVisibilityProps,
    backgroundColor: Color,
    textColor: Color,
    buffAnswerFooterTextFontSize: TextUnit,
    buffAnswerFooterTextLineHeight: TextUnit
) {
    val stateText = text ?: return

    val stateTextAnnotatedString = buildAnnotatedString {
        append(stateText)
        if (!subText.isNullOrBlank()) {
            withStyle(
                style = SpanStyle(
                    fontSize = 7.sp
                )
            ) {
                append(subText)
            }
        }
    }
    DisappearingAnimatedVisibility(
        modifier = modifier.fillMaxSize(),
        props = textSlideIn,
        enter = slideInVertically(
            animationSpec = textSlideIn.enterAnimationSpec,
            initialOffsetY = { it },
        ),
        exit = slideOutVertically(
            animationSpec = textSlideIn.exitAnimationSpec,
            targetOffsetY = { -it },
        ),
    ) {
        Text(
            modifier = modifier
                .fillMaxSize()
                .background(backgroundColor),
            text = stateTextAnnotatedString,
            style = BuffTheme.typography.buff.caption.copy(
                color = textColor,
                fontSize = buffAnswerFooterTextFontSize,
                fontWeight = FontWeight.Bold,
                lineHeight = buffAnswerFooterTextLineHeight,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FooterData.getFooter() {
    return when (this) {
        is FooterData.PercentageData -> {
            PercentageFooter(
                percentage = percentage,
                percentageBackgroundColor = percentageBackgroundColor,
                percentageProgressColor = percentageProgressColor,
                percentageTextColor = percentageTextColor,
                progressSlideIn = progressSlideIn,
                buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize,
                liveStats = liveStats
            )
        }
        is FooterData.TextData -> {
            StateTextFooter(
                text = text,
                subText = subText,
                textSlideIn = textSlideIn,
                backgroundColor = backgroundColor,
                textColor = textColor,
                buffAnswerFooterTextFontSize = BuffTheme.textUnits.buffAnswerTextFontSize,
                buffAnswerFooterTextLineHeight = BuffTheme.textUnits.buffAnswerFooterTextLineHeight,
            )
        }
        is FooterData.TextProgress -> {
            StateTextPercentageFooter(
                textData = textData,
                percentageData = percentageData
            )
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedCounterPercentage(
    modifier: Modifier = Modifier,
    count: Int,
    style: TextStyle
) {
    var oldCount by remember {
        mutableStateOf(count)
    }
    var duration by remember {
        mutableStateOf(0)
    }
    var isMore by remember {
        mutableStateOf(false)
    }
    val counter by animateIntAsState(
        targetValue = oldCount,
        animationSpec = tween(
            durationMillis = 2000,
            easing = LinearEasing
        )
    )
    DisposableEffect(count) {
        val difference = (oldCount - count).absoluteValue
        if (difference != 0) {
            duration = (2000 / difference)
            isMore = oldCount < count
        }
        oldCount = count
        onDispose { }
    }
    Row(modifier = modifier) {
        val countString = counter.toString()
        val oldCountString = oldCount.toString()
        for (i in countString.indices) {
            val oldChar = oldCountString.getOrNull(i)
            val newChar = countString[i]
            val char = if (oldChar == newChar) {
                oldCountString[i]
            } else {
                countString[i]
            }
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    if (isMore) {
                        slideInVertically(
                            animationSpec = tween(duration)
                        ) { it } with
                                slideOutVertically(
                                    animationSpec = tween(duration)
                                ) { -it }
                    } else {
                        slideInVertically(
                            animationSpec = tween(duration)
                        ) { -it } with
                                slideOutVertically(
                                    animationSpec = tween(duration)
                                ) { it }
                    }
                },
            ) { character ->
                Text(
                    text = character.toString(),
                    style = style,
                    softWrap = false
                )
            }
        }
        Text(
            text = "%",
            style = style,
            softWrap = false
        )
    }
}

@Preview
@Composable
fun qweqwe() {
    val counter = remember { mutableStateOf(0) }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedCounterPercentage(
                count = counter.value,
                style = TextStyle.Default.copy(fontSize = 40.sp)
            )
            Button(onClick = {
                counter.value = if (counter.value == 0) 100 else 0
            }) {
                Text(text = "Animate")
            }
        }
    }
}

@Composable
fun CardMultiLayer(
    modifier: Modifier,
    backgroundColor: Color,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(backgroundColor)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize(),
            onDraw = {
                drawPath(
                    path = Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(0f, size.height * 0.8F)
                        lineTo(0f, 0f)
                        close()
                    },
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0x2BFFFFFF),
                            Color(0x08FFFFFF)
                        ),
                        start = Offset(0F, size.height * 0.8F),
                        end = Offset(size.width, 0F)
                    )
                )
            }
        )
        content()
    }
}







