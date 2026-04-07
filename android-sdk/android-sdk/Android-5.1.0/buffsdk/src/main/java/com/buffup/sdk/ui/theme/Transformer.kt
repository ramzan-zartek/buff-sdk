package com.buffup.sdk.ui.theme

import androidx.compose.ui.graphics.Color
import com.buffup.sdk.models.themes.*

// Core
private fun Long.toComposeColor(): Color {
    return Color(this)
}

internal fun GradientThemeColors.toComposeColors(): Gradient {
    return Gradient(
        weak = weak?.toComposeColor(),
        medium = medium?.toComposeColor(),
        strong = strong?.toComposeColor(),
        degrees = degrees
    )
}

internal fun BackgroundGradientWithTextThemeColors.toComposeColors(): BackgroundGradientWithTextColors {
    return BackgroundGradientWithTextColors(
        background = background.toComposeColors(),
        text = text.toComposeColor()
    )
}

internal fun BackgroundWithTextThemeColors.toComposeColors(): BackgroundWithTextColors {
    return BackgroundWithTextColors(
        background = background.toComposeColor(),
        text = text.toComposeColor()
    )
}

internal fun BackgroundWithBorderedTextThemeColors.toComposeColors(): BackgroundWithBorderedTextColors {
    return BackgroundWithBorderedTextColors(
        background = background.toComposeColor(),
        text = text.toComposeColor(),
        border = border.toComposeColor()
    )
}

internal fun SemanticThemeColors.toComposeColors(): SemanticColors {
    return SemanticColors(
        success = success.toComposeColor(),
        error = error.toComposeColor()
    )
}

// Buffs
internal fun SliderBuffThemeColors.toComposeColors(): SliderBuffColors {
    return SliderBuffColors(
        sliderBackgroundGradient = sliderBackgroundGradient.toComposeColors(),
        sliderPill = sliderPill.toComposeColors(),
        sliderBackdrop = sliderBackdrop.toComposeColor(),
        sliderPillPercentageText = sliderPillPercentageText.toComposeColor()
    )
}

internal fun StarRatingBuffThemeColors.toComposeColors(): StarRatingBuffColors {
    return StarRatingBuffColors(
        starBackground = starBackground.toComposeColors(),
        starBackdrop = starBackdrop.toComposeColor()
    )
}

internal fun BuffThemeColors.toComposeColors(): BuffColors {
    return BuffColors(
        default = default.toComposeColors(),
        slider = slider.toComposeColors(),
        starRating = starRating.toComposeColors(),
        inverse = inverse.toComposeColor()
    )
}

// Button
internal fun ButtonThemeColors.toComposeColors(): ButtonColors {
    return ButtonColors(
        primary = primary.toComposeColors(),
        secondary = secondary.toComposeColors(),
        tertiary = tertiary.toComposeColors(),
        cta = cta.toComposeColors(),
        expand = expand.toComposeColors(),
        danger = danger.toComposeColors(),
        announcement = announcement.toComposeColors(),
        share = share.toComposeColors(),
        tabNavigation = tabNavigation.toComposeColors()
    )
}

// Nav Bar
internal fun NavBarThemeColors.toComposeColors(): NavBarColors {
    return NavBarColors(
        default = default.toComposeColors(),
        selected = selected.toComposeColors(),
    )
}

// Info Pill
internal fun InfoPillThemeColors.toComposeColors(): InfoPillColors {
    return InfoPillColors(
        default = default.toComposeColors(),
        action = action.toComposeColor(),
        semantic = semantic.toComposeColors()
    )
}

// Answer Tiles
internal fun AnswerTileComponentThemeColors.toComposeColors(): AnswerTileComponentColors {
    return AnswerTileComponentColors(
        background = background.toComposeColor(),
        text = text.toComposeColor(),
        percentageBackground = percentageBackground.toComposeColor()
    )
}

internal fun PercentageComponentThemeColors.toComposeColors(): PercentageComponentColors {
    return PercentageComponentColors(
        background = background.toComposeColor(),
        text = text.toComposeColor(),
        bar = bar.toComposeColor()
    )
}

internal fun AnswerTileThemeColors.toComposeColors(): AnswerTileColors {
    return AnswerTileColors(
        default = default.toComposeColors(),
        body = body.toComposeColors(),
        selected = selected.toComposeColors(),
        success = success.toComposeColors(),
        wrong = wrong.toComposeColors(),
        winner = winner.toComposeColors(),
        imagePlaceHolder = imagePlaceHolder.toComposeColor(),
        bodySupporting = bodySupporting.toComposeColor(),
        percentage = percentage.toComposeColors()
    )
}

// Shades
internal fun ShadeThemeColors.toComposeColors(): ShadeColors {
    return ShadeColors(
        white = white.toComposeColor(),
        black = black.toComposeColor()
    )
}

// Floating Panel
internal fun VipThemeColors.toComposeColors(): VipColors {
    return VipColors(
        default = default.toComposeColors(),
        accent = accent.toComposeColors()
    )
}

internal fun FloatingPanelThemeColors.toComposeColors(): FloatingPanelColors {
    return FloatingPanelColors(
        default = default.toComposeColors(),
        vip = vip.toComposeColors(),
        accent = accent.toComposeColors(),
        banner = banner.toComposeColors(),
        friends = friends.toComposeColors(),
        profile = profile.toComposeColor(),
        actionSheet = actionSheet.toComposeColor(),
        toggleSwitch = toggleSwitch.toComposeColor(),
        navBar = navBar.toComposeColor(),
        icon = icon.toComposeColor(),
        border = border.toComposeColor(),
        inverse = inverse.toComposeColor(),
        transparentBackDrop = transparentBackDrop.toComposeColor(),
        linkButton = linkButton.toComposeColor(),
        muted = muted.toComposeColor(),
        semantic = semantic.toComposeColors(),
        textField = textField.toComposeColor(),
        mobileOverlay = mobileOverlay.toComposeColor()
    )
}

internal fun AccentThemeColors.toComposeColors(): AccentColors {
    return AccentColors(
        default = default.toComposeColors(),
        warning = warning.toComposeColors(),
        muted = muted.toComposeColors()
    )
}

// Leaderboard
internal fun LeaderboardComponentThemeColors.toComposeColors(): LeaderboardComponentColors {
    return LeaderboardComponentColors(
        default = default.toComposeColors(),
        selected = selected.toComposeColors()
    )
}

internal fun LeaderboardThemeColors.toComposeColors(): LeaderboardColors {
    return LeaderboardColors(
        standard = standard.toComposeColors(),
        vip = vip.toComposeColors()
    )
}

// Timer
internal fun TimerThemeColors.toComposeColors(): TimerColors {
    return TimerColors(
        background = background.toComposeColor(),
        start = start.toComposeColor(),
        middle = middle.toComposeColor(),
        end = end.toComposeColor()
    )
}

// Reactions
internal fun ReactionPanelThemeColors.toComposeColors(): ReactionPanelColors {
    return ReactionPanelColors(
        default = default.toComposeColors(),
        action = action.toComposeColor(),
        inverse = inverse.toComposeColor()
    )
}

// Stream Winners
internal fun StreamWinnersThemeColors.toComposeColors(): StreamWinnersColors {
    return StreamWinnersColors(
        default = default.toComposeColors(),
        vip = vip.toComposeColors()
    )
}

internal fun StreamWinnersDefaultThemeColors.toComposeColors(): StreamWinnersDefaultColors {
    return StreamWinnersDefaultColors(
        default = default.toComposeColors(),
        patterns = patterns.toComposeColor(),
        pill = pill.toComposeColors(),
        inverse = inverse.toComposeColor()
    )
}

internal fun StreamWinnersVipThemeColors.toComposeColors(): StreamWinnersVipColors {
    return StreamWinnersVipColors(
        label = label.toComposeColors(),
        pill = pill.toComposeColors(),
        default = default.toComposeColors(),
        inverse = inverse.toComposeColor()
    )
}

// Chat Panel
internal fun ChatPanelThemeColors.toComposeColors(): ChatPanelColors {
    return ChatPanelColors(
        chatBox = chatBox.toComposeColors(),
        default = default.toComposeColors()
    )
}

internal fun ChatBoxThemeColors.toComposeColors(): ChatBoxColors {
    return ChatBoxColors(
        text = text.toComposeColor(),
        background = background.toComposeColor(),
        disabled = disabled.toComposeColor()
    )
}

internal fun ChatPanelDefaultThemeColors.toComposeColors(): ChatPanelDefaultColors {
    return ChatPanelDefaultColors(
        scroller = scroller.toComposeColor(),
        text = text.toComposeColor(),
        background = background.toComposeColors(),
        time = time.toComposeColor(),
        overlay = overlay.toComposeColor()
    )
}

// Theme
internal fun ThemeColors.toComposeColors(): Colors {
    return Colors(
        buff = buff.toComposeColors(),
        button = button.toComposeColors(),
        navBar = navBar.toComposeColors(),
        pointsDeck = pointsDeck.toComposeColors(),
        infoPill = infoPill.toComposeColors(),
        answerTile = answerTile.toComposeColors(),
        shades = shades.toComposeColors(),
        floatingPanel = floatingPanel.toComposeColors(),
        leaderboard = leaderboard.toComposeColors(),
        timer = timer.toComposeColors(),
        reactionPanel = reactionPanel.toComposeColors(),
        streamWinners = streamWinners.toComposeColors(),
        chatPanel = chatPanel.toComposeColors()
    )
}