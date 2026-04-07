package com.buffup.sdk.ui.compose.buff.common.card.grid

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.animation.*
import com.buffup.sdk.ui.compose.buff.common.IconPlaceholder
import com.buffup.sdk.ui.compose.buff.common.ImageIconPlaceholder
import com.buffup.sdk.ui.compose.buff.common.card.model.FooterData
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.gifPainter
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient
import com.buffup.sdk.ui.theme.asGradient
import kotlin.math.roundToInt

@Composable
internal fun GridBuff(
    gridTileFooterWidthNormal: Dp,
    gridTileHeightHighlight: Dp,
    buffAnswerTextFontSize: TextUnit,
    footerTextTextSize: TextUnit,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
    arrowIconSize: androidx.compose.ui.geometry.Size,
    imageUrl: String?,
    boxBackgroundColor: Color,
    text: String,
    textColor: Color,
    footerData: FooterData?,
    answerIsSelected: Boolean,
    answerResultTint: Color,
    contentAlpha: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        ContentGrid(
            imageUrl = imageUrl,
            gridTileHeightHighlight = gridTileHeightHighlight,
            buffAnswerTextFontSize = buffAnswerTextFontSize,
            arrowIconSize = arrowIconSize,
            boxBackgroundColor = boxBackgroundColor,
            text = text,
            textColor = textColor,
            answerIsSelected = answerIsSelected,
            answerResultTint = answerResultTint,
            footer = {
                footerData?.let {
                    GridFooter(
                        modifier = Modifier.width(gridTileFooterWidthNormal),
                        footerData = it,
                        footerTextTextSize = footerTextTextSize,
                        subtextFontSize = subtextFontSize,
                        footerImageSize = footerImageSize
                    )
                }
            }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BuffTheme.colors.answerTile.body.background.copy(alpha = 1f - contentAlpha))
        )
    }
}

@Composable
internal fun ContentGrid(
    modifier: Modifier = Modifier,
    gridTileHeightHighlight: Dp,
    buffAnswerTextFontSize: TextUnit,
    arrowIconSize: androidx.compose.ui.geometry.Size,
    imageUrl: String?,
    boxBackgroundColor: Color,
    text: String,
    textColor: Color,
    answerIsSelected: Boolean,
    answerResultTint: Color,
    footer: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(gridTileHeightHighlight)
            .background(color = BuffTheme.colors.answerTile.body.background),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ImageIconPlaceholder(
            modifier = Modifier
                .fillMaxHeight()
                .width(gridTileHeightHighlight * 29 / 21),
            painter = gifPainter(url = imageUrl) {
                crossfade(enable = true)
            },
            contentDescription = "Answer image",
            contentScale = ContentScale.Crop,
        ) {
            IconPlaceholder(
                modifier = Modifier.scale(0.8F),
                painter = painterResource(id = R.drawable.sportbuff_img_placeholder_answer),
                contentDescription = null,
                tint = BuffTheme.colors.answerTile.imagePlaceHolder,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(weight = 1F)
                .background(color = boxBackgroundColor),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 8.dp),
                style = BuffTheme.typography.buff.body.copy(
                    color = textColor,
                    fontSize = buffAnswerTextFontSize,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = buffAnswerTextFontSize,
                    textAlign = TextAlign.Start,
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (answerIsSelected) {
            ArrowIcon(
                modifier = Modifier,
                answerResultTint = answerResultTint,
                arrowIconSize = arrowIconSize
            )
        }
        footer()
    }
}

@Composable
internal fun GridFooter(
    modifier: Modifier = Modifier,
    footerData: FooterData,
    footerTextTextSize: TextUnit = BuffTheme.textUnits.buffAnswerFooterTextFontSize,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(BuffTheme.colors.answerTile.default.background),
        contentAlignment = Alignment.Center,
    ) {
        footerData.getFooter(footerTextTextSize, subtextFontSize, footerImageSize)
    }
}

@Composable
internal fun StateTextPercentageGridFooter(
    textData: FooterData.TextData,
    percentageData: FooterData.PercentageData,
    footerTextTextSize: TextUnit = BuffTheme.textUnits.buffAnswerFooterTextFontSize,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
) {
    textData.getFooter(footerTextTextSize, subtextFontSize, footerImageSize)
    percentageData.getFooter(footerTextTextSize, subtextFontSize, footerImageSize)
}

@Composable
internal fun StateTextGridFooter(
    modifier: Modifier = Modifier,
    text: String?,
    subText: String?,
    footerTextTextSize: TextUnit = BuffTheme.textUnits.buffAnswerFooterTextFontSize,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
    textSlideIn: DisappearingVisibilityProps,
    backgroundColor: Color,
    textColor: Color,
    icon: Int?
) {
    val stateText = text ?: return
    val stateTextAnnotatedString = buildAnnotatedString {
        append(stateText)
        append("\n")
        if (!subText.isNullOrBlank()) {
            val captionStyle = BuffTheme.typography.buff.caption
            withStyle(
                style = SpanStyle(
                    fontSize = subtextFontSize,
                    fontFamily = captionStyle.fontFamily,
                    fontWeight = captionStyle.fontWeight,
                    fontStyle = captionStyle.fontStyle,
                    letterSpacing = captionStyle.letterSpacing
                )
            ) {
                append(subText.trim())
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
        if (icon != null) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier.size(footerImageSize.width.dp),
                    painter = painterResource(id = icon),
                    contentDescription = "result"
                )
            }
        } else {
            Text(
                modifier = modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .wrapContentHeight(),
                text = stateTextAnnotatedString,
                style = BuffTheme.typography.buff.caption.copy(
                    color = textColor,
                    fontSize = footerTextTextSize,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = footerTextTextSize,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun PercentageGridFooter(
    modifier: Modifier = Modifier,
    percentage: Int,
    percentageBackgroundColor: Color,
    percentageProgressColor: Gradient,
    percentageTextColor: Color,
    animationSpec: TweenPropSpec<Float>,
    progressSlideIn: DisappearingVisibilityProps,
    buffAnswerFooterTextFontSize: TextUnit = BuffTheme.textUnits.buffAnswerFooterTextFontSize
) {
    val progressFraction = percentage / 100F
    val progress = TargetPropMeta.create(
        title = "AnswerFooterProgressValue",
        initialValue = 0F,
        targetValue = progressFraction,
        animationSpec = animationSpec,
        initializer = FloatProp.default(),
    ).value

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
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(percentageBackgroundColor),
            contentAlignment = Alignment.BottomStart,
        ) {
            VerticalProgress(
                modifier = Modifier.fillMaxSize(),
                backgroundColor = BuffTheme.colors.answerTile.default.background.copy(0.64F),
                progressColor = percentageProgressColor.solid(),
                progress = progress,
            )
            Text(
                text = "${(progress * 100).roundToInt()}%",
                modifier = Modifier
                    .align(Alignment.Center),
                style = BuffTheme.typography.buff.caption.copy(
                    color = percentageTextColor,
                    fontSize = buffAnswerFooterTextFontSize,
                    fontWeight = FontWeight.Bold,
                    lineHeight = buffAnswerFooterTextFontSize,
                    textAlign = TextAlign.Center,
                )
            )
        }
    }
}

@Composable
fun VerticalProgress(
    progress: Float,
    backgroundColor: Color,
    progressColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(backgroundColor)
            .fillMaxSize()
    ) {
        val backgroundWeight = 1F - progress
        Box(
            modifier = Modifier
                .conditional(
                    condition = backgroundWeight != 0F,
                    ifBlock = {
                        weight(backgroundWeight * 10)
                    },
                    elseBlock = {
                        height(0.dp)
                    }
                )
                .fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .conditional(
                    condition = progress != 0F,
                    ifBlock = {
                        weight(progress * 10)
                    },
                    elseBlock = {
                        height(0.dp)
                    }
                )
                .fillMaxWidth()
                .background(progressColor)
        )
    }
}

@Composable
private fun ArrowIcon(
    modifier: Modifier,
    answerResultTint: Color,
    arrowIconSize: androidx.compose.ui.geometry.Size
) {
    Image(
        modifier = modifier
            .width(arrowIconSize.width.dp)
            .height(arrowIconSize.height.dp),
        painter = painterResource(R.drawable.sportbuff_ic_answer_pick_selection_indicator_horizontal),
        colorFilter = ColorFilter.tint(answerResultTint),
        contentDescription = "Indicates your choice",
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
private fun FooterData.getFooter(
    footerTextTextSize: TextUnit,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size
) {
    return when (this) {
        is FooterData.PercentageData -> {
            PercentageGridFooter(
                percentage = percentage,
                percentageBackgroundColor = percentageBackgroundColor,
                percentageProgressColor = percentageProgressColor,
                percentageTextColor = percentageTextColor,
                animationSpec = animationSpec,
                progressSlideIn = progressSlideIn
            )
        }
        is FooterData.TextData -> {
            StateTextGridFooter(
                text = text,
                subText = subText,
                textSlideIn = textSlideIn,
                backgroundColor = backgroundColor,
                textColor = textColor,
                icon = iconRes,
                footerTextTextSize = footerTextTextSize,
                subtextFontSize = subtextFontSize,
                footerImageSize = footerImageSize
            )
        }
        is FooterData.TextProgress -> {
            StateTextPercentageGridFooter(
                textData = textData,
                percentageData = percentageData,
                footerTextTextSize = footerTextTextSize,
                subtextFontSize = subtextFontSize,
                footerImageSize = footerImageSize
            )
        }
    }
}

/** ======================== Preview ======================== */

@Preview
@Composable
fun ContentGridPreview() {
    ContentGrid(
        modifier = Modifier
            .width(200.dp)
            .height(48.dp),
        imageUrl = null,
        boxBackgroundColor = Color.Red,
        text = "Content",
        textColor = Color.White,
        answerIsSelected = true,
        answerResultTint = Color.Blue,
        gridTileHeightHighlight = 46.dp,
        buffAnswerTextFontSize = 12.sp,
        arrowIconSize = androidx.compose.ui.geometry.Size(12F, 20F),
    ) {
        StateTextGridFooterPreview()
    }
}

@Preview
@Composable
fun StateTextGridFooterPreview() {
    StateTextGridFooter(
        modifier = Modifier
            .height(48.dp)
            .width(76.dp),
        text = "10",
        subText = "pts",
        textSlideIn = DisappearingVisibilityProps.create(
            visibilityDelayMillis = 1000,
            visibilityDurationMillis = null,
            enterAnimDurationMillis = 1000
        ),
        backgroundColor = Color.White,
        textColor = Color.Black,
        icon = null,
        footerTextTextSize = 12.sp,
        subtextFontSize = 8.sp,
        footerImageSize = androidx.compose.ui.geometry.Size(50f, 50f)
    )
}

@Preview
@Composable
fun PercentageGridFooterPreview() {
    PercentageGridFooter(
        modifier = Modifier
            .height(48.dp)
            .width(76.dp),
        percentage = 40,
        percentageBackgroundColor = Color.Blue.copy(alpha = 0.4f),
        percentageProgressColor = Color.Blue.asGradient(),
        percentageTextColor = Color.White,
        animationSpec = TweenPropSpec(),
        progressSlideIn = DisappearingVisibilityProps.create(
            visibilityDelayMillis = 1000,
            visibilityDurationMillis = null,
            enterAnimDurationMillis = 1000
        )
    )
}

@Preview
@Composable
fun VerticalProgressPreview() {
    VerticalProgress(
        modifier = Modifier
            .height(48.dp)
            .width(76.dp),
        progress = 0.4f,
        backgroundColor = Color.Blue.copy(alpha = 0.4f),
        progressColor = Color.Blue
    )
}
