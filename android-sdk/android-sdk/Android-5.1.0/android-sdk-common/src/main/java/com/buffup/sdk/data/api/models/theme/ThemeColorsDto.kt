package com.buffup.sdk.data.api.models.theme

import com.google.gson.annotations.SerializedName

data class ThemeColorsDto(
    @SerializedName("buff")
    val buff: BuffColorsDto,
    @SerializedName("slider")
    val slider: SliderBuffColorsDto,
    @SerializedName("star")
    val star: StarRatingBuffColorsDto,
    @SerializedName("floatingPanel")
    val floatingPanel: FloatingPanelColorsDto,
    @SerializedName("pointsdeck")
    val pointsDeck: PointsDeckColorsDto,
    @SerializedName("infopill")
    val infoPill: InfoPillColorsDto,
    @SerializedName("button")
    val button: ButtonColorsDto,
    @SerializedName("answertile")
    val answerTile: AnswerTileColorsDto,
    @SerializedName("navbar")
    val navBar: NavBarColorsDto,
    @SerializedName("leaderboard")
    val leaderboard: LeaderboardColorsDto,
    @SerializedName("shades")
    val shades: ShadeColorsDto,
    @SerializedName("timer")
    val timer: TimerColorsDto,
    @SerializedName("reactionPanel")
    val reactionPanel: ReactionPanelColorsDto,
    @SerializedName("streamWinners")
    val streamWinners: StreamWinnersColorsDto,
    @SerializedName("chatpanel")
    val chatPanel: ChatPanelColorsDto
)

// Buff
data class BuffColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("inverse")
    val inverse: BackgroundColorDto
)

data class SliderBuffColorsDto(
    @SerializedName("default")
    val default: GradientBackgroundColorDto,
    @SerializedName("backdrop")
    val backdrop: BackgroundColorDto,
    @SerializedName("pill")
    val pill: BackgroundWithTextColorsDto,
    @SerializedName("pillPercentage")
    val pillPercentage: TextColorDto
)

data class StarRatingBuffColorsDto(
    @SerializedName("default")
    val default: GradientBackgroundColorDto,
    @SerializedName("backdrop")
    val backdrop: BackgroundColorDto
)

// Floating Panel
data class FloatingPanelColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("vip")
    val vip: VipColorsDto,
    @SerializedName("accent")
    val accent: AccentColorsDto,
    @SerializedName("banner")
    val banner: BackgroundWithTextColorsDto,
    @SerializedName("friends")
    val friends: BackgroundWithTextColorsDto,
    @SerializedName("profile")
    val profile: BackgroundColorDto,
    @SerializedName("actionSheet")
    val actionSheet: BackgroundColorDto,
    @SerializedName("toggleSwitch")
    val toggleSwitch: BackgroundColorDto,
    @SerializedName("navigationBar")
    val navBar: BackgroundColorDto,
    @SerializedName("icons")
    val icons: BackgroundColorDto,
    @SerializedName("border")
    val border: BackgroundColorDto,
    @SerializedName("inverse")
    val inverse: BackgroundColorDto,
    @SerializedName("transparentbackdrop")
    val transparentBackDrop: BackgroundColorDto,
    @SerializedName("linkbutton")
    val linkButton: TextColorDto,
    @SerializedName("muted")
    val muted: TextColorDto,
    @SerializedName("semantic")
    val semantic: SemanticColorsDto,
    @SerializedName("textfield")
    val textField: BackgroundColorDto,
    @SerializedName("mobileoverlay")
    val mobileOverlay: BackgroundColorDto
)

data class VipColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("accent")
    val accent: BackgroundWithTextColorsDto
)

data class AccentColorsDto(
    @SerializedName("default")
    val default: BackgroundWithTextColorsDto,
    @SerializedName("warning")
    val warning: BackgroundWithTextColorsDto,
    @SerializedName("muted")
    val muted: BackgroundWithTextColorsDto
)

// PointsDeck
data class PointsDeckColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto
)

// Info Pill
data class InfoPillColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("action")
    val action: TextColorDto,
    @SerializedName("semantic")
    val semantic: SemanticColorsDto
)

// Button
data class ButtonColorsDto(
    @SerializedName("primary")
    val primary: BackgroundWithTextColorsDto,
    @SerializedName("secondary")
    val secondary: BackgroundWithTextColorsDto,
    @SerializedName("tertiary")
    val tertiary: BackgroundWithTextColorsDto,
    @SerializedName("cta")
    val cta: BackgroundWithTextColorsDto,
    @SerializedName("expand")
    val expand: BackgroundWithTextColorsDto,
    @SerializedName("danger")
    val danger: BackgroundWithTextColorsDto,
    @SerializedName("announcement")
    val announcement: BackgroundWithTextColorsDto,
    @SerializedName("share")
    val share: BackgroundWithTextColorsDto,
    @SerializedName("tabnavigation")
    val tabNavigation: BackgroundWithTextColorsDto
)

// Answer tiles
data class AnswerTileColorsDto(
    @SerializedName("default")
    val default: BackgroundWithTextColorsDto,
    @SerializedName("body")
    val body: BackgroundWithTextColorsDto,
    @SerializedName("selected")
    val selected: AnswerTileComponentColorsDto,
    @SerializedName("success")
    val success: AnswerTileComponentColorsDto,
    @SerializedName("wrong")
    val wrong: AnswerTileComponentColorsDto,
    @SerializedName("winner")
    val winner: AnswerTileComponentColorsDto,
    @SerializedName("imageplaceholder")
    val imagePlaceHolder: BackgroundColorDto,
    @SerializedName("bodysupporting")
    val bodySupporting: BackgroundColorDto,
    @SerializedName("percentage")
    val percentage: PercentageComponentColorsDto
)

data class AnswerTileComponentColorsDto(
    @SerializedName("bg")
    val background: ColorDto,
    @SerializedName("text")
    val text: ColorDto,
    @SerializedName("percentageBg")
    val percentageBackground: ColorDto
)

data class PercentageComponentColorsDto(
    @SerializedName("bg")
    val background: ColorDto,
    @SerializedName("text")
    val text: ColorDto,
    @SerializedName("bar")
    val bar: ColorDto
)

// Nav Bar
data class NavBarColorsDto(
    @SerializedName("default")
    val default: BackgroundWithTextColorsDto,
    @SerializedName("selected")
    val selected: BackgroundWithTextColorsDto
)

// Leaderboard
data class LeaderboardColorsDto(
    @SerializedName("standard")
    val standard: LeaderboardComponentColorsDto,
    @SerializedName("vip")
    val vip: LeaderboardComponentColorsDto
)

data class LeaderboardComponentColorsDto(
    @SerializedName("default")
    val default: BackgroundWithTextColorsDto,
    @SerializedName("selected")
    val selected: BackgroundWithTextColorsDto
)

// Shades
data class ShadeColorsDto(
    @SerializedName("white")
    val white: ColorDto,
    @SerializedName("black")
    val black: ColorDto
)

// Timer
data class TimerColorsDto(
    @SerializedName("background")
    val background: ColorDto,
    @SerializedName("start")
    val start: ColorDto,
    @SerializedName("middle")
    val middle: ColorDto,
    @SerializedName("end")
    val end: ColorDto
)

// Reactions
data class ReactionPanelColorsDto(
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("action")
    val action: TextColorDto,
    @SerializedName("inverse")
    val inverse: BackgroundColorDto
)

// StreamWinners
data class StreamWinnersColorsDto(
    @SerializedName("default")
    val default: StreamWinnersDefaultColorsDto,
    @SerializedName("vip")
    val vip: StreamWinnersVipColorsDto
)

data class StreamWinnersDefaultColorsDto(
    @SerializedName("patterns")
    val patterns: BackgroundColorDto,
    @SerializedName("pill")
    val pill: BackgroundWithTextColorsDto,
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("inverse")
    val inverse: BackgroundColorDto
)

data class StreamWinnersVipColorsDto(
    @SerializedName("label")
    val label: BackgroundWithBorderedTextColorsDto,
    @SerializedName("pill")
    val pill: BackgroundWithTextColorsDto,
    @SerializedName("default")
    val default: BackgroundGradientWithTextColorsDto,
    @SerializedName("inverse")
    val inverse: BackgroundColorDto
)

// Chat
data class ChatPanelColorsDto(
    @SerializedName("chatbox")
    val chatBox: ChatBoxColorsDto,
    @SerializedName("default")
    val default: ChatPanelDefaultColorsDto
)

data class ChatBoxColorsDto(
    @SerializedName("text")
    val text: ColorDto,
    @SerializedName("bg")
    val background: ColorDto,
    @SerializedName("disabled")
    val disabled: ColorDto
)

data class ChatPanelDefaultColorsDto(
    @SerializedName("scroller")
    val scroller: ColorDto,
    @SerializedName("text")
    val text: ColorDto,
    @SerializedName("bg")
    val background: GradientColorsDto,
    @SerializedName("time")
    val time: ColorDto,
    @SerializedName("overlay")
    val overlay: ColorDto
)

// CORE
data class ColorDto(
    @SerializedName("value")
    val value: String
)

data class GradientColorsDto(
    @SerializedName("startColor")
    val startColor: String?,
    @SerializedName("endColor")
    val endColor: String?,
    @SerializedName("rotation")
    val rotation: Float
)

data class TextColorDto(
    @SerializedName("text")
    val text: ColorDto
)

data class BackgroundColorDto(
    @SerializedName("bg")
    val background: ColorDto
)

data class GradientBackgroundColorDto(
    @SerializedName("bg")
    val background: GradientColorsDto
)

data class BackgroundWithTextColorsDto(
    @SerializedName("bg")
    val background: ColorDto,
    @SerializedName("text")
    val text: ColorDto
)

data class BackgroundGradientWithTextColorsDto(
    @SerializedName("bg")
    val background: GradientColorsDto,
    @SerializedName("text")
    val text: ColorDto
)

data class BackgroundWithBorderedTextColorsDto(
    @SerializedName("bg")
    val background: ColorDto,
    @SerializedName("text")
    val text: ColorDto,
    @SerializedName("border")
    val border: ColorDto,
)

data class SemanticColorsDto(
    @SerializedName("success")
    val success: ColorDto,
    @SerializedName("error")
    val error: ColorDto
)

