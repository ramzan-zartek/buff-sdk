package com.buffup.sdk.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal class Dimens(
    val generalDimens: GeneralDimens,
    val timerDimens: TimerDimens,
    val questionWithAuthorDimens: QuestionWithAuthorDimens,
    val announcementDimens: AnnouncementDimens,
    val streamWinnerDimens: StreamWinnerDimens = StreamWinnerDimens(),
    val answerDimens: AnswerDimens,
    val ratingDimens: RatingDimens,
    val sliderDimens: SliderDimens
)

internal class AnnouncementDimens(
    val actionButtonMargin: Dp,
    val actionButtonPaddingHorizontal: Dp,
    val actionButtonPaddingVertical: Dp
)

internal class GeneralDimens(
    val padding: Dp,
    val cardWidthNormal: Dp,
    val cardWidthLarge: Dp,
    val cardAdditionalTileWidth: Dp = 94.dp
)

internal class TimerDimens(
    val containerMinHeight: Dp,
    val progressHeight: Dp,
    val marginBetweenComponents: Dp,
    val closeButtonHeight: Dp
)

internal class QuestionWithAuthorDimens(
    val imageSize: Size
)

internal class StreamWinnerDimens(
    val cardWidth: Dp = 315.dp,
    val additionalTileMinHeight: Dp = 174.dp,
)

internal class AnswerDimens(
    val cardStroke: Dp = 1.dp,
    val cardStrokeSelected: Dp = 2.dp,
    val tileMarginVertical: Dp,
    val tileWidthNormal: Dp,
    val tileWidthHighlight: Dp = tileWidthNormal + 4.dp,
    val tileHeightNormal: Dp,
    val tileHeightHighlight: Dp = tileHeightNormal + tileMarginVertical,
    val tileFooterHeightHighlight: Dp = 17.dp,
    val tileFooterHeightNormal: Dp = 16.dp,
    val gridTileHeightNormal: Dp,
    val gridTileHeightHighlight: Dp = gridTileHeightNormal,
    val gridTileFooterWidthNormal: Dp,
    val footerImageSize: Size,
    val arrowIconSize: Size
)

internal class RatingDimens(
    val starsMarginTop: Dp,
    val starsMarginTopWithAverage: Dp,
    val starsMarginBottom: Dp,
    val starsMarginBottomWithAverage: Dp,
    val averageRatingMarginBottom: Dp,
    val starsMarginHorizontal: Dp,
    val starsMarginBetween: Dp
)

internal class SliderDimens(
    val sliderWidth: Dp,
    val sliderHeight: Dp,
    val cursorSize: Dp,
    val sliderPaddingHorizontal: Dp
)
