package com.buffup.sdk.ui.theme

import androidx.compose.ui.unit.TextUnit

internal data class TextUnits(
    val buffAnswerFooterTextFontSize: TextUnit,
    val buffAnswerFooterTextLineHeight: TextUnit,
    val buffAnswerTextFontSize: TextUnit,
    val buffAnswerTextLineHeight: TextUnit,
    val buffAuthorTitleLineHeight: TextUnit,
    val buffSliderTextFontSize: TextUnit,
    val buffSliderTextLineHeight: TextUnit,
    val buffTextLineHeight: TextUnit,
    val buffTextLineHeightMin: TextUnit,
    val buffFooterSubtextFontSize: TextUnit,
    val timerTextUnits: TimerTextUnits,
    val announcementTextUnits: AnnouncementTextUnits,
    val questionWithAuthorTextUnits: QuestionWithAuthorTextUnits,
    val ratingTextUnits: RatingTextUnits
)

internal data class AnnouncementTextUnits(
    val actionButtonTextSize: TextUnit
)

internal data class TimerTextUnits(
    val timerTextSize: TextUnit,
    val timerTextLinerHeight: TextUnit,
)

internal data class QuestionWithAuthorTextUnits(
    val authorTitleFontSize: TextUnit,
    val questionFontSize: TextUnit,
    val questionFontSizeMin: TextUnit
)

internal data class RatingTextUnits(
    val averageFontSize: TextUnit
)
