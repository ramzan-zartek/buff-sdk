package com.buffup.sdk.models.themes

internal data class ThemeColors(
    val buff: BuffThemeColors,
    val button: ButtonThemeColors,
    val navBar: NavBarThemeColors,
    val pointsDeck: BackgroundGradientWithTextThemeColors,
    val infoPill: InfoPillThemeColors,
    val answerTile: AnswerTileThemeColors,
    val floatingPanel: FloatingPanelThemeColors,
    val leaderboard: LeaderboardThemeColors,
    val shades: ShadeThemeColors,
    val timer: TimerThemeColors,
    val reactionPanel: ReactionPanelThemeColors,
    val streamWinners: StreamWinnersThemeColors,
    val chatPanel: ChatPanelThemeColors
)

// Buff
internal data class BuffThemeColors(
    val default: BackgroundGradientWithTextThemeColors,
    val slider: SliderBuffThemeColors,
    val starRating: StarRatingBuffThemeColors,
    val inverse: Long
)

internal data class SliderBuffThemeColors(
    val sliderBackgroundGradient: GradientThemeColors,
    val sliderPill: BackgroundWithTextThemeColors,
    val sliderBackdrop: Long,
    val sliderPillPercentageText: Long
)

internal data class StarRatingBuffThemeColors(
    val starBackground: GradientThemeColors,
    val starBackdrop: Long
)

// Button
internal data class ButtonThemeColors(
    val primary: BackgroundWithTextThemeColors,
    val secondary: BackgroundWithTextThemeColors,
    val tertiary: BackgroundWithTextThemeColors,
    val cta: BackgroundWithTextThemeColors,
    val expand: BackgroundWithTextThemeColors,
    val danger: BackgroundWithTextThemeColors,
    val announcement: BackgroundWithTextThemeColors,
    val share: BackgroundWithTextThemeColors,
    val tabNavigation: BackgroundWithTextThemeColors
)

// Nav Bar
internal data class NavBarThemeColors(
    val default: BackgroundWithTextThemeColors,
    val selected: BackgroundWithTextThemeColors
)

// Info Pill
internal data class InfoPillThemeColors(
    val default: BackgroundGradientWithTextThemeColors,
    val action: Long,
    val semantic: SemanticThemeColors
)

// Answer tiles
internal data class AnswerTileThemeColors(
    val default: BackgroundWithTextThemeColors,
    val body: BackgroundWithTextThemeColors,
    val selected: AnswerTileComponentThemeColors,
    val success: AnswerTileComponentThemeColors,
    val wrong: AnswerTileComponentThemeColors,
    val winner: AnswerTileComponentThemeColors,
    val imagePlaceHolder: Long,
    val bodySupporting: Long,
    val percentage: PercentageComponentThemeColors
)

internal data class AnswerTileComponentThemeColors(
    val background: Long,
    val text: Long,
    val percentageBackground: Long
)

// Floating Panel
internal data class FloatingPanelThemeColors(
    val default: BackgroundGradientWithTextThemeColors,
    val vip: VipThemeColors,
    val accent: AccentThemeColors,
    val banner: BackgroundWithTextThemeColors,
    val friends: BackgroundWithTextThemeColors,
    val profile: Long,
    val actionSheet: Long,
    val toggleSwitch: Long,
    val navBar: Long,
    val icon: Long,
    val border: Long,
    val inverse: Long,
    val transparentBackDrop: Long,
    val linkButton: Long,
    val muted: Long,
    val semantic: SemanticThemeColors,
    val textField: Long,
    val mobileOverlay: Long
)

internal data class VipThemeColors(
    val default: BackgroundGradientWithTextThemeColors,
    val accent: BackgroundWithTextThemeColors
)

internal data class AccentThemeColors(
    val default: BackgroundWithTextThemeColors,
    val muted: BackgroundWithTextThemeColors,
    val warning: BackgroundWithTextThemeColors
)

// Leaderboard
internal data class LeaderboardThemeColors(
    val standard: LeaderboardComponentThemeColors,
    val vip: LeaderboardComponentThemeColors
)

internal data class LeaderboardComponentThemeColors(
    val default: BackgroundWithTextThemeColors,
    val selected: BackgroundWithTextThemeColors
)

// Shades
internal data class ShadeThemeColors(
    val white: Long,
    val black: Long
)

// Timer
internal data class TimerThemeColors(
    val background: Long,
    val start: Long,
    val middle: Long,
    val end: Long
)

// Reactions
internal data class ReactionPanelThemeColors(
    val default: BackgroundGradientWithTextThemeColors,
    val action: Long,
    val inverse: Long
)

// Stream Winners
internal data class StreamWinnersThemeColors(
    val default: StreamWinnersDefaultThemeColors,
    val vip: StreamWinnersVipThemeColors
)

internal data class StreamWinnersDefaultThemeColors(
    val patterns: Long,
    val pill: BackgroundWithTextThemeColors,
    val default: BackgroundGradientWithTextThemeColors,
    val inverse: Long
)

internal data class StreamWinnersVipThemeColors(
    val label: BackgroundWithBorderedTextThemeColors,
    val pill: BackgroundWithTextThemeColors,
    val default: BackgroundGradientWithTextThemeColors,
    val inverse: Long
)

// Chat Panel
internal data class ChatPanelThemeColors(
    val chatBox: ChatBoxThemeColors,
    val default: ChatPanelDefaultThemeColors
)

internal data class ChatBoxThemeColors(
    val text: Long,
    val background: Long,
    val disabled: Long
)

internal data class ChatPanelDefaultThemeColors(
    val scroller: Long,
    val text: Long,
    val background: GradientThemeColors,
    val time: Long,
    val overlay: Long
)

// CORE
internal data class BackgroundWithTextThemeColors(
    val background: Long,
    val text: Long
)

internal data class BackgroundGradientWithTextThemeColors(
    val background: GradientThemeColors,
    val text: Long
)

internal data class BackgroundWithBorderedTextThemeColors(
    val background: Long,
    val text: Long,
    val border: Long
)

internal data class SemanticThemeColors(
    val success: Long,
    val error: Long
)

internal data class PercentageComponentThemeColors(
    val background: Long,
    val text: Long,
    val bar: Long
)

internal data class GradientThemeColors(
    val strong: Long?,
    val medium: Long?,
    val weak: Long?,
    val degrees: Float
)