package com.buffup.sdk.ui.compose.buff.common.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.buffup.sdk.common.extensions.insertEscapeCharacters
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.isHorizontal
import com.buffup.sdk.ui.buffs.data.BuffAnswerCompiled
import com.buffup.sdk.ui.buffs.data.BuffAnswerResult
import com.buffup.sdk.ui.compose.buff.common.card.grid.GridBuff
import com.buffup.sdk.ui.compose.buff.common.card.horizontal.HorizontalBuff
import com.buffup.sdk.ui.compose.buff.common.card.model.FooterData
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun AnswerCard(
    position: Int,
    answer: BuffAnswerCompiled,
    questionAnimDuration: Int,
    answerRevealDuration: Int,
    answerFlipDuration: Int,
    editable: Boolean,
    layout: Layout,
    containerWidth: Dp,
    tileWidthNormal: Dp,
    tileHeightNormal: Dp,
    tileFooterHeightNormal: Dp,
    tileWidthHighlight: Dp,
    tileHeightHighlight: Dp,
    tileFooterHeightHighlight: Dp,
    cardStroke: Dp,
    cardStrokeSelected: Dp,
    buffAnswerTextFontSize: TextUnit,
    buffAnswerTextLineHeight: TextUnit,
    buffAnswerFooterTextFontSize: TextUnit,
    buffAnswerFooterTextLineHeight: TextUnit,
    gridTileFooterWidthNormal: Dp,
    gridTileHeightHighlight: Dp,
    footerTextTextSize: TextUnit,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
    arrowIconSize: androidx.compose.ui.geometry.Size,
    onAnswerClick: (BuffAnswerCompiled) -> Unit,
) {
    val properties = CardProperties.generateProperties(
        position = position,
        answer = answer,
        containerWidth = containerWidth,
        durationQuestionAnim = questionAnimDuration,
        totalDurationRevealAnim = answerRevealDuration,
        totalDurationFlipAnim = answerFlipDuration,
        cardLayout = layout,
        tileWidthNormal = tileWidthNormal,
        tileHeightNormal = tileHeightNormal,
        tileFooterHeightNormal = tileFooterHeightNormal,
        tileWidthHighlight = tileWidthHighlight,
        tileHeightHighlight = tileHeightHighlight,
        tileFooterHeightHighlight = tileFooterHeightHighlight
    )

    val contentReveal = properties.revealSpec.value.card
    val content = properties.contentSpec.value
    val boxSize = content.box
    Box(
        modifier = Modifier
            .width(boxSize.width)
            .conditional(
                condition = layout.isHorizontal(),
                ifBlock = {
                    height(boxSize.height)
                },
                elseBlock = {
                    wrapContentHeight()
                }
            )
            .padding(horizontal = content.paddingHorizontal, vertical = content.paddingVertical)
            .alpha(contentReveal.alpha)
            .scale(contentReveal.scale)
            .offset(x = contentReveal.offsetX, y = contentReveal.offsetY),
        contentAlignment = Alignment.Center,
    ) {
        Front(
            answer = answer,
            properties = properties,
            editable = editable,
            layout = layout,
            cardStroke = cardStroke,
            cardStrokeSelected = cardStrokeSelected,
            buffAnswerTextFontSize = buffAnswerTextFontSize,
            buffAnswerTextLineHeight = buffAnswerTextLineHeight,
            buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize,
            buffAnswerFooterTextLineHeight = buffAnswerFooterTextLineHeight,
            gridTileFooterWidthNormal = gridTileFooterWidthNormal,
            gridTileHeightHighlight = gridTileHeightHighlight,
            footerTextTextSize = footerTextTextSize,
            subtextFontSize = subtextFontSize,
            footerImageSize = footerImageSize,
            arrowIconSize = arrowIconSize,
            onAnswerClick = onAnswerClick,
        )
        if (properties.flipSpec.value.back.alpha > 0F) {
            Back(
                properties = properties,
            )
        }
    }
}

@Composable
private fun Back(
    properties: CardProperties,
) {
    val cardFlip = properties.flipSpec.value.back
    val cardSize = properties.contentSpec.value.card

    Card(
        modifier = Modifier
            .width(cardSize.width)
            .height(cardSize.height)
            .alpha(cardFlip.alpha)
            .graphicsLayer {
                rotationX = cardFlip.rotationX
                rotationY = cardFlip.rotationY
            },
        backgroundColor = BuffTheme.colors.answerTile.default.background.copy(alpha = 1F),
        content = {},
    )
}

@Composable
private fun Front(
    answer: BuffAnswerCompiled,
    properties: CardProperties,
    editable: Boolean,
    layout: Layout,
    cardStroke: Dp,
    cardStrokeSelected: Dp,
    buffAnswerTextFontSize: TextUnit,
    buffAnswerTextLineHeight: TextUnit,
    buffAnswerFooterTextFontSize: TextUnit,
    buffAnswerFooterTextLineHeight: TextUnit,
    gridTileFooterWidthNormal: Dp,
    gridTileHeightHighlight: Dp,
    footerTextTextSize: TextUnit,
    subtextFontSize: TextUnit,
    footerImageSize: androidx.compose.ui.geometry.Size,
    arrowIconSize: androidx.compose.ui.geometry.Size,
    onAnswerClick: (BuffAnswerCompiled) -> Unit,
) {
    val cardFlip = properties.flipSpec.value.front
    val cardSize = properties.contentSpec.value.card
    val answerIsSelected = answer.result.isSelected
    val stroke = if (answerIsSelected) cardStrokeSelected else cardStroke
    Card(
        modifier = Modifier
            .width(cardSize.width)
            .height(cardSize.height)
            .padding(stroke)
            .alpha(cardFlip.alpha)
            .graphicsLayer {
                rotationX = cardFlip.rotationX
                rotationY = cardFlip.rotationY
            }
            .clickable(enabled = answer.attributes.isSelectable && editable) { onAnswerClick(answer) },
        backgroundColor = properties.answerResult.strokeColor,
        border = BorderStroke(
            stroke,
            properties.answerResult.strokeColor
        ),
    ) {
        val imageUrl = answer.result.imageURL
        val boxBackgroundColor = answer.result.backgroundColor?.let { Color(it) }
            ?: BuffTheme.colors.answerTile.body.background
        val text = answer.result.text.insertEscapeCharacters()
        val textColor = answer.result.foregroundColor?.let { Color(it) }
            ?: BuffTheme.colors.answerTile.body.text
        val answerResultTint = properties.answerResult.strokeColor
        val contentAlpha = properties.contentAlpha.value
        val cardWidth = properties.contentSpec.value.card.width
        val footerHeight = properties.contentSpec.value.footer

        val footerData = if (answer.result.showFooter) {
            when (val answerResult = answer.result) {
                is BuffAnswerResult.NotResolved -> {
                    if (answerResult.liveMode && answerResult.footerValues != null) {
                        generatePercentageFooterData(
                            properties = properties,
                            footerValues = answerResult.footerValues,
                            buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize,
                            liveStats = true
                        )
                    } else {
                        generateTextFooterData(properties, answer)
                    }
                }
                is BuffAnswerResult.Resolved -> when {
                    answerResult.showPercentage && answerResult.showState -> {
                        generateTextProgressFooterData(
                            properties = properties,
                            answer = answer,
                            footerValues = answerResult.footerValues,
                            buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize
                        )
                    }
                    answerResult.showPercentage -> generatePercentageFooterData(
                        properties = properties,
                        footerValues = answerResult.footerValues,
                        buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize
                    )
                    answerResult.showState -> generateTextFooterData(properties, answer)
                    else -> null
                }
            }
        } else {
            null
        }
        if (layout.isHorizontal()) {
            HorizontalBuff(
                imageUrl = imageUrl,
                boxBackgroundColor = boxBackgroundColor,
                text = text,
                textColor = textColor,
                footerData = footerData,
                answerIsSelected = answerIsSelected,
                answerResultTint = answerResultTint,
                contentAlpha = contentAlpha,
                cardWidth = cardWidth,
                footerHeight = footerHeight,
                buffAnswerTextFontSize = buffAnswerTextFontSize,
                buffAnswerTextLineHeight = buffAnswerTextLineHeight
            )
        } else {
            GridBuff(
                imageUrl = imageUrl,
                boxBackgroundColor = boxBackgroundColor,
                text = text,
                textColor = textColor,
                footerData = footerData,
                answerIsSelected = answerIsSelected,
                answerResultTint = answerResultTint,
                contentAlpha = contentAlpha,
                gridTileFooterWidthNormal = gridTileFooterWidthNormal,
                gridTileHeightHighlight = gridTileHeightHighlight,
                buffAnswerTextFontSize = buffAnswerTextFontSize,
                footerTextTextSize = footerTextTextSize,
                subtextFontSize = subtextFontSize,
                footerImageSize = footerImageSize,
                arrowIconSize = arrowIconSize
            )
        }
    }
}

private fun generateTextProgressFooterData(
    properties: CardProperties,
    answer: BuffAnswerCompiled,
    footerValues: BuffAnswerResult.FooterValues,
    buffAnswerFooterTextFontSize: TextUnit
): FooterData.TextProgress {
    return FooterData.TextProgress(
        textData = generateTextFooterData(properties = properties, answer = answer),
        percentageData = generatePercentageFooterData(
            properties = properties,
            footerValues = footerValues,
            buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize
        )
    )
}

private fun generateTextFooterData(
    properties: CardProperties,
    answer: BuffAnswerCompiled
): FooterData.TextData {
    return FooterData.TextData(
        text = answer.result.footerStateText,
        subText = answer.result.footerStateTextSubscript,
        textSlideIn = properties.stateTextSlideIn,
        backgroundColor = properties.answerResult.footerStateTextBackgroundColor,
        textColor = properties.answerResult.footerStateTextColor,
        iconRes = properties.answerResult.footerStateIconRes
    )
}

private fun generatePercentageFooterData(
    properties: CardProperties,
    footerValues: BuffAnswerResult.FooterValues,
    buffAnswerFooterTextFontSize: TextUnit,
    liveStats: Boolean = false
): FooterData.PercentageData {
    return FooterData.PercentageData(
        percentage = footerValues.percentage,
        percentageBackgroundColor = footerValues.footerPercentageBackgroundColor,
        percentageProgressColor = footerValues.footerPercentageProgressColor,
        percentageTextColor = footerValues.footerPercentageTextColor,
        animationSpec = properties.stateProgressAnimSpec,
        progressSlideIn = properties.stateProgressSlideIn,
        buffAnswerFooterTextFontSize = buffAnswerFooterTextFontSize,
        liveStats = liveStats
    )
}
