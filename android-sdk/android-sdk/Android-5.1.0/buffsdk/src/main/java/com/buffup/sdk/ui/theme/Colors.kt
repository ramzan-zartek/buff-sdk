package com.buffup.sdk.ui.theme

import androidx.compose.ui.graphics.Color

internal class Colors(
    val buff: BuffColors,
    val button: ButtonColors,
    val navBar: NavBarColors,
    val pointsDeck: BackgroundGradientWithTextColors,
    val infoPill: InfoPillColors,
    val answerTile: AnswerTileColors,
    val floatingPanel: FloatingPanelColors,
    val leaderboard: LeaderboardColors,
    val shades: ShadeColors,
    val timer: TimerColors,
    val reactionPanel: ReactionPanelColors,
    val streamWinners: StreamWinnersColors,
    val chatPanel: ChatPanelColors
)

internal data class BuffColors(
    val default: BackgroundGradientWithTextColors,
    val slider: SliderBuffColors,
    val starRating: StarRatingBuffColors,
    val inverse: Color
)

internal data class SliderBuffColors(
    val sliderBackgroundGradient: Gradient,
    val sliderPill: BackgroundWithTextColors,
    val sliderBackdrop: Color,
    val sliderPillPercentageText: Color
)

internal data class StarRatingBuffColors(
    val starBackground: Gradient,
    val starBackdrop: Color
)

internal data class ButtonColors(
    val primary: BackgroundWithTextColors,
    val secondary: BackgroundWithTextColors,
    val tertiary: BackgroundWithTextColors,
    val cta: BackgroundWithTextColors,
    val expand: BackgroundWithTextColors,
    val danger: BackgroundWithTextColors,
    val announcement: BackgroundWithTextColors,
    val share: BackgroundWithTextColors,
    val tabNavigation: BackgroundWithTextColors
)

internal data class NavBarColors(
    val default: BackgroundWithTextColors,
    val selected: BackgroundWithTextColors
)

internal data class InfoPillColors(
    val default: BackgroundGradientWithTextColors,
    val action: Color,
    val semantic: SemanticColors
)

internal data class AnswerTileColors(
    val default: BackgroundWithTextColors,
    val body: BackgroundWithTextColors,
    val selected: AnswerTileComponentColors,
    val success: AnswerTileComponentColors,
    val wrong: AnswerTileComponentColors,
    val winner: AnswerTileComponentColors,
    val imagePlaceHolder: Color,
    val bodySupporting: Color,
    val percentage: PercentageComponentColors
)

internal data class FloatingPanelColors(
    val default: BackgroundGradientWithTextColors,
    val vip: VipColors,
    val accent: AccentColors,
    val banner: BackgroundWithTextColors,
    val friends: BackgroundWithTextColors,
    val profile: Color,
    val actionSheet: Color,
    val toggleSwitch: Color,
    val navBar: Color,
    val icon: Color,
    val border: Color,
    val inverse: Color,
    val transparentBackDrop: Color,
    val linkButton: Color,
    val muted: Color,
    val semantic: SemanticColors,
    val textField: Color,
    val mobileOverlay: Color
)

internal data class LeaderboardColors(
    val standard: LeaderboardComponentColors,
    val vip: LeaderboardComponentColors
)

internal data class AccentColors(
    val default: BackgroundWithTextColors,
    val warning: BackgroundWithTextColors,
    val muted: BackgroundWithTextColors
)

internal data class ShadeColors(
    val white: Color,
    val black: Color
)

internal data class TimerColors(
    val background: Color,
    val start: Color,
    val middle: Color,
    val end: Color
)

internal data class ReactionPanelColors(
    val default: BackgroundGradientWithTextColors,
    val action: Color,
    val inverse: Color
)

internal data class StreamWinnersColors(
    val default: StreamWinnersDefaultColors,
    val vip: StreamWinnersVipColors
)

internal data class StreamWinnersDefaultColors(
    val patterns: Color,
    val pill: BackgroundWithTextColors,
    val default: BackgroundGradientWithTextColors,
    val inverse: Color
)

internal data class StreamWinnersVipColors(
    val label: BackgroundWithBorderedTextColors,
    val pill: BackgroundWithTextColors,
    val default: BackgroundGradientWithTextColors,
    val inverse: Color
)

// Chat Panel
internal data class ChatPanelColors(
    val chatBox: ChatBoxColors,
    val default: ChatPanelDefaultColors
)

internal data class ChatBoxColors(
    val text: Color,
    val background: Color,
    val disabled: Color
)

internal data class ChatPanelDefaultColors(
    val scroller: Color,
    val text: Color,
    val background: Gradient,
    val time: Color,
    val overlay: Color
)

internal data class VipColors(
    val default: BackgroundGradientWithTextColors,
    val accent: BackgroundWithTextColors
)

internal data class BackgroundWithTextColors(
    val background: Color,
    val text: Color
)

internal data class BackgroundGradientWithTextColors(
    val background: Gradient,
    val text: Color
)

internal data class BackgroundWithBorderedTextColors(
    val background: Color,
    val text: Color,
    val border: Color
)

internal data class SemanticColors(
    val success: Color,
    val error: Color
)

internal data class AnswerTileComponentColors(
    val background: Color,
    val text: Color,
    val percentageBackground: Color
)

internal data class PercentageComponentColors(
    val background: Color,
    val text: Color,
    val bar: Color
)

internal data class LeaderboardComponentColors(
    val default: BackgroundWithTextColors,
    val selected: BackgroundWithTextColors
)

internal open class Gradient(
    val strong: Color?,
    val medium: Color?,
    val weak: Color?,
    val degrees: Float = 45F
) {
    open fun solid() = strong ?: medium ?: weak ?: Color.Transparent
}

internal fun Gradient.colors() = listOfNotNull(strong, medium, weak)

internal fun Color.asGradient() = Gradient(
    strong = this,
    medium = this,
    weak = this
)