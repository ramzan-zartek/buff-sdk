package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.animation.core.Transition
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.gifPainter
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Dimens
import com.buffup.sdk.ui.theme.TextUnits

@Composable
internal fun QuestionWithAuthor(
    modifier: Modifier = Modifier,
    properties: QuestionWithAuthorProperties,
    contentAlignmentHorizontal: Alignment.Horizontal = Alignment.Start,
    contentTextAlign: TextAlign = TextAlign.Start,
    authorImageURL: String?,
    authorName: String?,
    question: String,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top,
    ) {
        if (!authorImageURL.isNullOrBlank()) {
            val imageRadius = 4.dp
            val imageRadiusPx = with(LocalDensity.current) { imageRadius.toPx() }
            Image(
                modifier = Modifier
                    .width(properties.imageSize.width.dp)
                    .height(properties.imageSize.height.dp)
                    .clip(RoundedCornerShape(imageRadius)),
                painter = gifPainter(url = authorImageURL) {
                    crossfade(true)
                    placeholder(R.drawable.sportbuff_ic_default_author)
                    error(R.drawable.sportbuff_ic_default_author)
                },
                contentDescription = "Author image",
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(
            modifier = Modifier.weight(weight = 1F),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = contentAlignmentHorizontal,
        ) {
            if (!authorName.isNullOrBlank()) {
                Text(
                    text = authorName,
                    style = BuffTheme.typography.buff.body.copy(
                        color = BuffTheme.colors.buff.default.text,
                        fontSize = properties.authorTitleFontSize,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = BuffTheme.textUnits.buffAuthorTitleLineHeight,
                        textAlign = TextAlign.Start,
                    ),
                )
            }

            val fontSize: TextUnit
            val lineHeight: TextUnit
            if (question.length <= 60) {
                fontSize = properties.questionFontSize
                lineHeight = BuffTheme.textUnits.buffTextLineHeight
            } else {
                fontSize = properties.questionFontSizeMin
                lineHeight = BuffTheme.textUnits.buffTextLineHeightMin
            }

            Text(
                text = question,
                style = BuffTheme.typography.buff.body.copy(
                    color = BuffTheme.colors.buff.default.text,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    lineHeight = lineHeight,
                    textAlign = contentTextAlign,
                ),
            )
        }
    }
}

internal class QuestionWithAuthorProperties(
    val imageSize: Size,
    val authorTitleFontSize: TextUnit,
    val questionFontSize: TextUnit,
    val questionFontSizeMin: TextUnit
)

@Composable
internal fun generateExpandableQuestionWithAuthorProperties(
    collapsedProperties: QuestionWithAuthorProperties,
    expandedProperties: QuestionWithAuthorProperties,
    transition: Transition<Boolean>
): QuestionWithAuthorProperties {
    val imageSize by transition.animateExpandedSize(
        label = "imageSize",
        collapsedValue = collapsedProperties.imageSize,
        expandedValue = expandedProperties.imageSize
    )
    val authorTitleFontSize by transition.animateExpandedTextUnit(
        label = "authorTitleFontSize",
        collapsedValue = collapsedProperties.authorTitleFontSize,
        expandedValue = expandedProperties.authorTitleFontSize
    )
    val questionFontSize by transition.animateExpandedTextUnit(
        label = "questionFontSize",
        collapsedValue = collapsedProperties.questionFontSize,
        expandedValue = expandedProperties.questionFontSize
    )
    val questionFontSizeMin by transition.animateExpandedTextUnit(
        label = "questionFontSizeMin",
        collapsedValue = collapsedProperties.questionFontSizeMin,
        expandedValue = expandedProperties.questionFontSizeMin
    )
    return QuestionWithAuthorProperties(
        imageSize = imageSize,
        authorTitleFontSize = authorTitleFontSize.sp,
        questionFontSize = questionFontSize.sp,
        questionFontSizeMin = questionFontSizeMin.sp
    )
}

@Suppress("RememberReturnType")
@Composable
internal fun generateQuestionWithAuthorProperties(
    dimens: Dimens,
    textUnits: TextUnits
): QuestionWithAuthorProperties {
    val questionWithAuthorDimens = dimens.questionWithAuthorDimens
    val questionWithAuthorTextUnits = textUnits.questionWithAuthorTextUnits
    return QuestionWithAuthorProperties(
        imageSize = questionWithAuthorDimens.imageSize,
        authorTitleFontSize = questionWithAuthorTextUnits.authorTitleFontSize,
        questionFontSize = questionWithAuthorTextUnits.questionFontSize,
        questionFontSizeMin = questionWithAuthorTextUnits.questionFontSizeMin
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuestionWithAuthorPreview() {
    ThemeWrapper {
        QuestionWithAuthor(
            authorImageURL = "https://buffup-api-staging.s3.eu-west-1.amazonaws.com" +
                    "/clients/6/authors/%25%21d%28string%3Dec8f2d79-fcf6-4ac4-975f-50b85c06354f%29" +
                    "/photo/original.png",
            authorName = "Script Writer",
            question = "The main Sport Buff question will go into this section here",
            properties = generateQuestionWithAuthorProperties(
                dimens = BuffTheme.dimens,
                textUnits = BuffTheme.textUnits
            )
        )
    }
}
