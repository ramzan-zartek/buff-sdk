package com.buffup.sdk.ui.theme

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.models.themes.ThemeData
import java.io.File
import java.util.*

internal class Theme(
    val dimens: Dimens,
    val dimensForExpandedBuff: Dimens,
    val displaySize: DisplaySize,
    val colors: Colors,
    val textUnits: TextUnits,
    val textUnitsForExpandedBuff: TextUnits,
    val typography: Typography,
)

internal fun ThemeData.createThemeWithDefaultOptions() = createThemeWithOptions(
    displaySize = DisplaySize.Default,
    orientation = Configuration.ORIENTATION_PORTRAIT
)

@OptIn(ExperimentalTextApi::class)
internal fun ThemeData.createThemeWithOptions(
    displaySize: DisplaySize,
    orientation: Int
): Theme {
    val colors: Colors = this.toComposeColors()

    val font1 = this.fonts.font1
    val font2 = this.fonts.font2
    val buffsTextFamily = if (font1.isDefaultFont) {
        FontFamilies.OpensSans.toFontFamily()
    } else {
        FontFamily(
            listOf(
                Font(File(font1.regular.uri), FontWeight.Normal),
                Font(File(font1.semiBold.uri), FontWeight.SemiBold),
                Font(File(font1.bold.uri), FontWeight.Bold),
            )
        )
    }
    val sdkTextFamily = if (font2.isDefaultFont) {
        FontFamilies.OpensSans.toFontFamily()
    } else {
        FontFamily(
            listOf(
                Font(File(font2.regular.uri), FontWeight.Normal),
                Font(File(font2.semiBold.uri), FontWeight.SemiBold),
                Font(File(font2.bold.uri), FontWeight.Bold),
            )
        )
    }

    val textUnits = displaySize.provideTextUnits()
    val textUnitsForExpandedBuff = displaySize.getLargerDisplaySize().provideTextUnits()
    return Theme(
        dimens = displaySize.provideDimens(orientation),
        dimensForExpandedBuff = displaySize.getLargerDisplaySize().provideDimens(orientation),
        displaySize = displaySize,
        colors = colors,
        textUnits = textUnits,
        textUnitsForExpandedBuff = textUnitsForExpandedBuff,
        typography = Typography(
            textUnits = textUnits,
            buffsTextFamily = sdkTextFamily,
            sdkTextFamily = buffsTextFamily,
        ),
    )
}

internal fun DisplaySize.provideDimens(orientation: Int): Dimens = when (this) {
    DisplaySize.EXTRA_SMALL -> Dimens(
        generalDimens = GeneralDimens(
            padding = 8.dp,
            cardWidthNormal = 204.dp,
            cardWidthLarge = if (orientation.isPortrait()) 320.dp else 332.dp
        ),
        timerDimens = TimerDimens(
            containerMinHeight = 18.dp,
            progressHeight = 4.dp,
            marginBetweenComponents = 8.dp,
            closeButtonHeight = 8.dp
        ),
        questionWithAuthorDimens = QuestionWithAuthorDimens(
            imageSize = Size(38F, 48F)
        ),
        announcementDimens = AnnouncementDimens(
            actionButtonMargin = 12.dp,
            actionButtonPaddingHorizontal = 8.dp,
            actionButtonPaddingVertical = 6.dp
        ),
        answerDimens = AnswerDimens(
            tileMarginVertical = 6.dp,
            tileWidthNormal = 60.dp,
            tileHeightNormal = 78.dp,
            gridTileHeightNormal = 34.dp,
            gridTileFooterWidthNormal = 26.dp,
            footerImageSize = Size(16F, 16F),
            arrowIconSize = Size(5F, 18F)
        ),
        ratingDimens = RatingDimens(
            starsMarginTop = 12.dp,
            starsMarginTopWithAverage = 12.dp,
            starsMarginBottom = 24.dp,
            starsMarginBottomWithAverage = 8.dp,
            averageRatingMarginBottom = 8.dp,
            starsMarginHorizontal = 34.dp,
            starsMarginBetween = 6.dp
        ),
        sliderDimens = SliderDimens(
            sliderWidth = 284.dp,
            sliderHeight = 12.dp,
            cursorSize = 24.dp,
            sliderPaddingHorizontal = 16.dp
        )
    )
    DisplaySize.SMALL -> Dimens(
        generalDimens = GeneralDimens(
            padding = 10.dp,
            cardWidthNormal = 266.dp,
            cardWidthLarge = 421.dp
        ),
        timerDimens = TimerDimens(
            containerMinHeight = 20.dp,
            progressHeight = 6.dp,
            marginBetweenComponents = 10.dp,
            closeButtonHeight = 10.dp
        ),
        questionWithAuthorDimens = QuestionWithAuthorDimens(
            imageSize = Size(49F, 62F)
        ),
        announcementDimens = AnnouncementDimens(
            actionButtonMargin = 14.dp,
            actionButtonPaddingHorizontal = 10.dp,
            actionButtonPaddingVertical = 6.dp
        ),
        answerDimens = AnswerDimens(
            tileMarginVertical = 7.dp,
            tileWidthNormal = 77.dp,
            tileHeightNormal = 99.dp,
            gridTileHeightNormal = 44.dp,
            gridTileFooterWidthNormal = 26.dp,
            footerImageSize = Size(16F, 16F),
            arrowIconSize = Size(6F, 22F)
        ),
        ratingDimens = RatingDimens(
            starsMarginTop = 12.dp,
            starsMarginTopWithAverage = 12.dp,
            starsMarginBottom = 34.dp,
            starsMarginBottomWithAverage = 10.dp,
            averageRatingMarginBottom = 10.dp,
            starsMarginHorizontal = 43.dp,
            starsMarginBetween = 8.dp
        ),
        sliderDimens = SliderDimens(
            sliderWidth = 360.dp,
            sliderHeight = 16.dp,
            cursorSize = 28.dp,
            sliderPaddingHorizontal = 20.dp
        )
    )
    DisplaySize.MEDIUM -> Dimens(
        generalDimens = GeneralDimens(
            padding = 12.dp,
            cardWidthNormal = 308.dp,
            cardWidthLarge = 508.dp
        ),
        timerDimens = TimerDimens(
            containerMinHeight = 22.dp,
            progressHeight = 6.dp,
            marginBetweenComponents = 12.dp,
            closeButtonHeight = 12.dp
        ),
        questionWithAuthorDimens = QuestionWithAuthorDimens(
            imageSize = Size(59F, 75F)
        ),
        announcementDimens = AnnouncementDimens(
            actionButtonMargin = 16.dp,
            actionButtonPaddingHorizontal = 12.dp,
            actionButtonPaddingVertical = 6.dp
        ),
        answerDimens = AnswerDimens(
            tileMarginVertical = 8.dp,
            tileWidthNormal = 92.dp,
            tileHeightNormal = 119.dp,
            gridTileHeightNormal = 54.dp,
            gridTileFooterWidthNormal = 32.dp,
            footerImageSize = Size(20F, 20F),
            arrowIconSize = Size(7F, 25F)
        ),
        ratingDimens = RatingDimens(
            starsMarginTop = 12.dp,
            starsMarginTopWithAverage = 12.dp,
            starsMarginBottom = 24.dp,
            starsMarginBottomWithAverage = 8.dp,
            averageRatingMarginBottom = 8.dp,
            starsMarginHorizontal = 34.dp,
            starsMarginBetween = 6.dp
        ),
        sliderDimens = SliderDimens(
            sliderWidth = 446.dp,
            sliderHeight = 20.dp,
            cursorSize = 36.dp,
            sliderPaddingHorizontal = 24.dp
        )
    )
    DisplaySize.LARGE -> Dimens(
        generalDimens = GeneralDimens(
            padding = 16.dp,
            cardWidthNormal = 497.dp,
            cardWidthLarge = 811.dp
        ),
        timerDimens = TimerDimens(
            containerMinHeight = 24.dp,
            progressHeight = 10.dp,
            marginBetweenComponents = 14.dp,
            closeButtonHeight = 16.dp
        ),
        questionWithAuthorDimens = QuestionWithAuthorDimens(
            imageSize = Size(94F, 119F)
        ),
        announcementDimens = AnnouncementDimens(
            actionButtonMargin = 20.dp,
            actionButtonPaddingHorizontal = 18.dp,
            actionButtonPaddingVertical = 10.dp
        ),
        answerDimens = AnswerDimens(
            tileMarginVertical = 10.dp,
            tileWidthNormal = 147.dp,
            tileHeightNormal = 187.dp,
            gridTileHeightNormal = 78.dp,
            gridTileFooterWidthNormal = 48.dp,
            footerImageSize = Size(28F, 28F),
            arrowIconSize = Size(9F, 32F)
        ),
        ratingDimens = RatingDimens(
            starsMarginTop = 12.dp,
            starsMarginTopWithAverage = 12.dp,
            starsMarginBottom = 24.dp,
            starsMarginBottomWithAverage = 8.dp,
            averageRatingMarginBottom = 8.dp,
            starsMarginHorizontal = 34.dp,
            starsMarginBetween = 6.dp
        ),
        sliderDimens = SliderDimens(
            sliderWidth = 744.dp,
            sliderHeight = 32.dp,
            cursorSize = 60.dp,
            sliderPaddingHorizontal = 40.dp
        )
    )
}

internal fun DisplaySize.provideTextUnits(): TextUnits = when (this) {
    DisplaySize.EXTRA_SMALL -> TextUnits(
        buffAnswerFooterTextFontSize = 10.sp,
        buffAnswerFooterTextLineHeight = 10.sp,
        buffAnswerTextFontSize = 10.sp,
        buffAnswerTextLineHeight = 10.sp,
        buffAuthorTitleLineHeight = 11.sp,
        buffSliderTextFontSize = 12.sp,
        buffSliderTextLineHeight = 14.sp,
        buffTextLineHeight = 17.sp,
        buffTextLineHeightMin = 15.sp,
        buffFooterSubtextFontSize = 8.sp,
        timerTextUnits = TimerTextUnits(
            timerTextSize = 10.sp,
            timerTextLinerHeight = 11.sp
        ),
        announcementTextUnits = AnnouncementTextUnits(
            actionButtonTextSize = 14.sp
        ),
        questionWithAuthorTextUnits = QuestionWithAuthorTextUnits(
            authorTitleFontSize = 10.sp,
            questionFontSize = 14.sp,
            questionFontSizeMin = 12.sp
        ),
        ratingTextUnits = RatingTextUnits(
            averageFontSize = 14.sp
        )
    )
    DisplaySize.SMALL -> TextUnits(
        buffAnswerFooterTextFontSize = 12.sp,
        buffAnswerFooterTextLineHeight = 14.sp,
        buffAnswerTextFontSize = 12.sp,
        buffAnswerTextLineHeight = 14.sp,
        buffAuthorTitleLineHeight = 13.sp,
        buffSliderTextFontSize = 16.sp,
        buffSliderTextLineHeight = 18.sp,
        buffTextLineHeight = 23.sp,
        buffTextLineHeightMin = 21.sp,
        buffFooterSubtextFontSize = 10.sp,
        timerTextUnits = TimerTextUnits(
            timerTextSize = 12.sp,
            timerTextLinerHeight = 13.sp
        ),
        announcementTextUnits = AnnouncementTextUnits(
            actionButtonTextSize = 18.sp
        ),
        questionWithAuthorTextUnits = QuestionWithAuthorTextUnits(
            authorTitleFontSize = 12.sp,
            questionFontSize = 18.sp,
            questionFontSizeMin = 16.sp
        ),
        ratingTextUnits = RatingTextUnits(
            averageFontSize = 18.sp
        )
    )
    DisplaySize.MEDIUM -> TextUnits(
        buffAnswerFooterTextFontSize = 14.sp,
        buffAnswerFooterTextLineHeight = 16.sp,
        buffAnswerTextFontSize = 14.sp,
        buffAnswerTextLineHeight = 16.sp,
        buffAuthorTitleLineHeight = 16.sp,
        buffSliderTextFontSize = 20.sp,
        buffSliderTextLineHeight = 22.sp,
        buffTextLineHeight = 27.sp,
        buffTextLineHeightMin = 25.sp,
        buffFooterSubtextFontSize = 12.sp,
        timerTextUnits = TimerTextUnits(
            timerTextSize = 14.sp,
            timerTextLinerHeight = 16.sp
        ),
        announcementTextUnits = AnnouncementTextUnits(
            actionButtonTextSize = 22.sp
        ),
        questionWithAuthorTextUnits = QuestionWithAuthorTextUnits(
            authorTitleFontSize = 14.sp,
            questionFontSize = 22.sp,
            questionFontSizeMin = 20.sp
        ),
        ratingTextUnits = RatingTextUnits(
            averageFontSize = 24.sp
        )
    )
    DisplaySize.LARGE -> TextUnits(
        buffAnswerFooterTextFontSize = 22.sp,
        buffAnswerFooterTextLineHeight = 24.sp,
        buffAnswerTextFontSize = 22.sp,
        buffAnswerTextLineHeight = 24.sp,
        buffAuthorTitleLineHeight = 24.sp,
        buffSliderTextFontSize = 34.sp,
        buffSliderTextLineHeight = 38.sp,
        buffTextLineHeight = 44.sp,
        buffTextLineHeightMin = 42.sp,
        buffFooterSubtextFontSize = 20.sp,
        timerTextUnits = TimerTextUnits(
            timerTextSize = 22.sp,
            timerTextLinerHeight = 24.sp
        ),
        announcementTextUnits = AnnouncementTextUnits(
            actionButtonTextSize = 36.sp
        ),
        questionWithAuthorTextUnits = QuestionWithAuthorTextUnits(
            authorTitleFontSize = 22.sp,
            questionFontSize = 36.sp,
            questionFontSizeMin = 34.sp
        ),
        ratingTextUnits = RatingTextUnits(
            averageFontSize = 36.sp
        )
    )
}

private object FontFamilies {
    val OpensSans = TypographyFamily(
        normal = R.font.opensans_regular,
        semiBold = R.font.opensans_semibold,
        bold = R.font.opensans_bold,
    )
}

internal fun Int.isPortrait(): Boolean {
    return this == Configuration.ORIENTATION_PORTRAIT
}

@Composable
internal fun isInPortraitMode(): Boolean {
    return LocalConfiguration.current.orientation.isPortrait()
}

internal fun DisplaySize.getLargerDisplaySize(): DisplaySize =
    when (this) {
        DisplaySize.EXTRA_SMALL -> DisplaySize.SMALL
        DisplaySize.SMALL -> DisplaySize.MEDIUM
        DisplaySize.MEDIUM -> DisplaySize.LARGE
        DisplaySize.LARGE -> DisplaySize.LARGE
    }

internal fun ThemeData.toComposeColors(): Colors {
    return this.lightColors.toComposeColors()
}
