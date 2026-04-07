package com.buffup.sdk.ui.compose.buff.common.card.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import com.buffup.sdk.ui.compose.animation.DisappearingVisibilityProps
import com.buffup.sdk.ui.compose.animation.TweenPropSpec
import com.buffup.sdk.ui.theme.Gradient

internal sealed class FooterData {

    internal class TextData(
        val text: String?,
        val subText: String?,
        val textSlideIn: DisappearingVisibilityProps,
        val backgroundColor: Color,
        val textColor: Color,
        val iconRes: Int?
    ) : FooterData()

    internal class PercentageData(
        val percentage: Int,
        val percentageBackgroundColor: Color,
        val percentageProgressColor: Gradient,
        val percentageTextColor: Color,
        val animationSpec: TweenPropSpec<Float>,
        val progressSlideIn: DisappearingVisibilityProps,
        val buffAnswerFooterTextFontSize: TextUnit,
        val liveStats: Boolean
    ) : FooterData()

    internal class TextProgress(
        val textData: TextData,
        val percentageData: PercentageData
    ) : FooterData()
}
