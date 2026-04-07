package com.buffup.sdk.ui.theme

import androidx.annotation.FontRes
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.compose.letterSpacingDense

internal class Typography(
    textUnits: TextUnits,
    buffsTextFamily: FontFamily,
    sdkTextFamily: FontFamily,
) {

    val buff: BuffTypography = BuffTypography(
        fontFamily = buffsTextFamily,
        body = TextStyle(
            fontFamily = buffsTextFamily,
            fontSize = textUnits.buffAnswerTextFontSize,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = textUnits.buffAnswerTextLineHeight,
            textAlign = null,
        ),
        button = TextStyle(
            fontFamily = buffsTextFamily,
            fontSize = 14.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Bold,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        ),
        caption = TextStyle(
            fontFamily = buffsTextFamily,
            fontSize = textUnits.buffAnswerFooterTextFontSize,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = textUnits.buffAnswerFooterTextLineHeight,
            textAlign = null,
        ),
        heading = TextStyle(
            fontFamily = buffsTextFamily,
            fontSize = textUnits.questionWithAuthorTextUnits.questionFontSize,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = textUnits.buffTextLineHeight,
            textAlign = null,
        ),
        title = TextStyle(
            fontFamily = buffsTextFamily,
            fontSize = textUnits.questionWithAuthorTextUnits.questionFontSize,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = textUnits.buffTextLineHeight,
            textAlign = null,
        ),
    )
    val sdk: SDKTypography = SDKTypography(
        fontFamily = sdkTextFamily,
        body = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 12.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = 12.sp,
            textAlign = null,
        ),
        button = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 10.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 10.sp.letterSpacingDense(times = 0.02F),
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
        ),
        caption = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 10.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = 11.sp,
            textAlign = null,
        ),
        heading = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 14.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = 21.sp,
            textAlign = null,
        ),
        title = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 14.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            letterSpacing = TextUnit.Unspecified,
            lineHeight = 21.sp,
            textAlign = null,
        ),
        overline = TextStyle(
            fontFamily = sdkTextFamily,
            fontSize = 10.sp,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 10.sp.letterSpacingDense(times = 0.02F),
            lineHeight = 10.sp,
            textAlign = null,
        ),
    )
}

internal abstract class BaseTypography {
    abstract val fontFamily: FontFamily
    abstract val body: TextStyle
    abstract val button: TextStyle
    abstract val caption: TextStyle
    abstract val heading: TextStyle
    abstract val title: TextStyle
}

internal class BuffTypography(
    override val fontFamily: FontFamily,
    override val body: TextStyle,
    override val button: TextStyle,
    override val caption: TextStyle,
    override val heading: TextStyle,
    override val title: TextStyle,
) : BaseTypography()

internal class SDKTypography(
    override val fontFamily: FontFamily,
    override val body: TextStyle,
    override val button: TextStyle,
    override val caption: TextStyle,
    override val heading: TextStyle,
    override val title: TextStyle,
    val overline: TextStyle,
) : BaseTypography()

//  Font Weight                                             Numerical Weight
//  "Thin", "Hairline"                                          100
//  "Extra Light", "Ultra Light"                                200
//  "Light", "Book"                                             300
//  "Normal", "Regular", "Roman", "Standard", "Plain"           400/Normal
//  "Medium", "Demi"                                            500
//  "Semi Bold", "Semi Bld", "Demi Bold", "Demi Bld"            600
//  "Bold", "Bld"                                               700/Bold
//  "Extra Bold", "Ultra Bold", "Extra Bld", "Ultra Bld"        800
//  "Black", "Heavy", "Ultra", "Fat", "Poster", "Ultra Black"   900
internal class TypographyFamily(
    @FontRes val normal: Int? = null,
    @FontRes val semiBold: Int? = null,
    @FontRes val bold: Int? = null,
)

internal fun TypographyFamily.toFontFamily() = FontFamily(
    listOfNotNull(
        normal?.let { resId ->
            Font(resId = resId, weight = FontWeight.Normal, style = FontStyle.Normal)
        },
        semiBold?.let { resId ->
            Font(resId = resId, weight = FontWeight.SemiBold, style = FontStyle.Normal)
        },
        bold?.let { resId ->
            Font(resId = resId, weight = FontWeight.Bold, style = FontStyle.Normal)
        }
    )
)
