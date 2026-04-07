package com.buffup.sdk.data.api.models.theme

import com.buffup.sdk.models.themes.*

// To Domain
private fun ColorDto.toDomainModel(): Long {
    return this.value.hexToLongColor()
}

private fun TextColorDto.toDomainModel(): Long {
    return this.text.toDomainModel()
}

private fun BackgroundColorDto.toDomainModel(): Long {
    return this.background.toDomainModel()
}

private fun GradientColorsDto.toDomainModel(): GradientThemeColors {
    return GradientThemeColors(
        weak = null,
        medium = this.startColor?.hexToLongColor(),
        strong = this.endColor?.hexToLongColor(),
        degrees = this.rotation
    )
}

private fun GradientBackgroundColorDto.toDomainModel(): GradientThemeColors {
    return this.background.toDomainModel()
}

private fun BackgroundWithTextColorsDto.toDomainModel(): BackgroundWithTextThemeColors {
    return BackgroundWithTextThemeColors(
        background = this.background.toDomainModel(),
        text = this.text.toDomainModel()
    )
}

private fun BackgroundGradientWithTextColorsDto.toDomainModel(): BackgroundGradientWithTextThemeColors {
    return BackgroundGradientWithTextThemeColors(
        background = this.background.toDomainModel(),
        text = this.text.toDomainModel()
    )
}

private fun BackgroundWithBorderedTextColorsDto.toDomainModel(): BackgroundWithBorderedTextThemeColors {
    return BackgroundWithBorderedTextThemeColors(
        background = this.background.toDomainModel(),
        text = this.text.toDomainModel(),
        border = this.border.toDomainModel()
    )
}

private fun SemanticColorsDto.toDomainModel(): SemanticThemeColors {
    return SemanticThemeColors(
        success = this.success.toDomainModel(),
        error = this.error.toDomainModel()
    )
}

private fun ReactionPanelColorsDto.toDomainModel(): ReactionPanelThemeColors {
    return ReactionPanelThemeColors(
        default = this.default.toDomainModel(),
        action = this.action.toDomainModel(),
        inverse = this.inverse.toDomainModel()
    )
}

private fun TimerColorsDto.toDomainModel(): TimerThemeColors {
    return TimerThemeColors(
        background = this.background.toDomainModel(),
        start = this.start.toDomainModel(),
        middle = this.middle.toDomainModel(),
        end = this.end.toDomainModel()
    )
}

private fun ShadeColorsDto.toDomainModel(): ShadeThemeColors {
    return ShadeThemeColors(
        white = this.white.toDomainModel(),
        black = this.black.toDomainModel()
    )
}

private fun LeaderboardComponentColorsDto.toDomainModel(): LeaderboardComponentThemeColors {
    return LeaderboardComponentThemeColors(
        default = this.default.toDomainModel(),
        selected = this.selected.toDomainModel()
    )
}

private fun LeaderboardColorsDto.toDomainModel(): LeaderboardThemeColors {
    return LeaderboardThemeColors(
        standard = this.standard.toDomainModel(),
        vip = this.vip.toDomainModel()
    )
}

private fun NavBarColorsDto.toDomainModel(): NavBarThemeColors {
    return NavBarThemeColors(
        default = this.default.toDomainModel(),
        selected = this.selected.toDomainModel()
    )
}

private fun PercentageComponentColorsDto.toDomainModel(): PercentageComponentThemeColors {
    return PercentageComponentThemeColors(
        background = this.background.toDomainModel(),
        text = this.text.toDomainModel(),
        bar = this.bar.toDomainModel()
    )
}

private fun AnswerTileComponentColorsDto.toDomainModel(): AnswerTileComponentThemeColors {
    return AnswerTileComponentThemeColors(
        background = this.background.toDomainModel(),
        text = this.text.toDomainModel(),
        percentageBackground = this.percentageBackground.toDomainModel()
    )
}

private fun AnswerTileColorsDto.toDomainModel(): AnswerTileThemeColors {
    return AnswerTileThemeColors(
        default = this.default.toDomainModel(),
        body = this.body.toDomainModel(),
        selected = this.selected.toDomainModel(),
        success = this.success.toDomainModel(),
        wrong = this.wrong.toDomainModel(),
        winner = this.winner.toDomainModel(),
        imagePlaceHolder = this.imagePlaceHolder.toDomainModel(),
        bodySupporting = this.bodySupporting.toDomainModel(),
        percentage = this.percentage.toDomainModel()
    )
}

private fun ButtonColorsDto.toDomainModel(): ButtonThemeColors {
    return ButtonThemeColors(
        primary = this.primary.toDomainModel(),
        secondary = this.secondary.toDomainModel(),
        tertiary = this.tertiary.toDomainModel(),
        cta = this.cta.toDomainModel(),
        expand = this.expand.toDomainModel(),
        danger = this.danger.toDomainModel(),
        announcement = this.announcement.toDomainModel(),
        share = this.share.toDomainModel(),
        tabNavigation = this.tabNavigation.toDomainModel()
    )
}

private fun InfoPillColorsDto.toDomainModel(): InfoPillThemeColors {
    return InfoPillThemeColors(
        default = this.default.toDomainModel(),
        action = this.action.toDomainModel(),
        semantic = this.semantic.toDomainModel()
    )
}

private fun PointsDeckColorsDto.toDomainModel(): BackgroundGradientWithTextThemeColors {
    return this.default.toDomainModel()
}

private fun VipColorsDto.toDomainModel(): VipThemeColors {
    return VipThemeColors(
        default = this.default.toDomainModel(),
        accent = this.accent.toDomainModel()
    )
}

private fun StreamWinnersColorsDto.toDomainModel(): StreamWinnersThemeColors {
    return StreamWinnersThemeColors(
        default = this.default.toDomainModel(),
        vip = this.vip.toDomainModel()
    )
}

private fun StreamWinnersDefaultColorsDto.toDomainModel(): StreamWinnersDefaultThemeColors {
    return StreamWinnersDefaultThemeColors(
        patterns = this.patterns.toDomainModel(),
        pill = this.pill.toDomainModel(),
        default = this.default.toDomainModel(),
        inverse = this.inverse.toDomainModel()
    )
}

private fun StreamWinnersVipColorsDto.toDomainModel(): StreamWinnersVipThemeColors {
    return StreamWinnersVipThemeColors(
        label = this.label.toDomainModel(),
        pill = this.pill.toDomainModel(),
        default = this.default.toDomainModel(),
        inverse = this.inverse.toDomainModel()
    )
}

private fun ChatPanelColorsDto.toDomainModel(): ChatPanelThemeColors {
    return ChatPanelThemeColors(
        chatBox = this.chatBox.toDomainModel(),
        default = this.default.toDomainModel()
    )
}

private fun ChatBoxColorsDto.toDomainModel(): ChatBoxThemeColors {
    return ChatBoxThemeColors(
        text = this.text.toDomainModel(),
        background = this.background.toDomainModel(),
        disabled = this.disabled.toDomainModel()
    )
}

private fun ChatPanelDefaultColorsDto.toDomainModel(): ChatPanelDefaultThemeColors {
    return ChatPanelDefaultThemeColors(
        scroller = this.scroller.toDomainModel(),
        text = this.text.toDomainModel(),
        background = this.background.toDomainModel(),
        time = this.time.toDomainModel(),
        overlay = this.overlay.toDomainModel()
    )
}

private fun FloatingPanelColorsDto.toDomainModel(): FloatingPanelThemeColors {
    return FloatingPanelThemeColors(
        default = this.default.toDomainModel(),
        vip = this.vip.toDomainModel(),
        accent = this.accent.toDomainModel(),
        banner = this.banner.toDomainModel(),
        friends = this.friends.toDomainModel(),
        profile = this.profile.toDomainModel(),
        actionSheet = this.actionSheet.toDomainModel(),
        toggleSwitch = this.toggleSwitch.toDomainModel(),
        navBar = this.navBar.toDomainModel(),
        icon = this.icons.toDomainModel(),
        border = this.border.toDomainModel(),
        inverse = this.inverse.toDomainModel(),
        transparentBackDrop = this.transparentBackDrop.toDomainModel(),
        linkButton = this.linkButton.toDomainModel(),
        muted = this.muted.toDomainModel(),
        semantic = this.semantic.toDomainModel(),
        textField = this.textField.toDomainModel(),
        mobileOverlay = this.mobileOverlay.toDomainModel()
    )
}

private fun AccentColorsDto.toDomainModel(): AccentThemeColors {
    return AccentThemeColors(
        default = this.default.toDomainModel(),
        warning = this.warning.toDomainModel(),
        muted = this.muted.toDomainModel()
    )
}

private fun StarRatingBuffColorsDto.toDomainModel(): StarRatingBuffThemeColors {
    return StarRatingBuffThemeColors(
        starBackground = this.default.toDomainModel(),
        starBackdrop = this.backdrop.toDomainModel()
    )
}

private fun SliderBuffColorsDto.toDomainModel(): SliderBuffThemeColors {
    return SliderBuffThemeColors(
        sliderBackgroundGradient = this.default.toDomainModel(),
        sliderPill = this.pill.toDomainModel(),
        sliderBackdrop = this.backdrop.toDomainModel(),
        sliderPillPercentageText = this.pillPercentage.toDomainModel()
    )
}

internal fun ThemeColorsDto.toDomainModel(): ThemeColors {
    return ThemeColors(
        buff = BuffThemeColors(
            default = this.buff.default.toDomainModel(),
            slider = this.slider.toDomainModel(),
            starRating = this.star.toDomainModel(),
            inverse = this.buff.inverse.toDomainModel()
        ),
        button = this.button.toDomainModel(),
        navBar = this.navBar.toDomainModel(),
        pointsDeck = this.pointsDeck.toDomainModel(),
        infoPill = this.infoPill.toDomainModel(),
        answerTile = this.answerTile.toDomainModel(),
        floatingPanel = this.floatingPanel.toDomainModel(),
        leaderboard = this.leaderboard.toDomainModel(),
        shades = this.shades.toDomainModel(),
        timer = this.timer.toDomainModel(),
        reactionPanel = this.reactionPanel.toDomainModel(),
        streamWinners = this.streamWinners.toDomainModel(),
        chatPanel = this.chatPanel.toDomainModel()
    )
}

// To DTO
private fun Long.toDto(): ColorDto {
    return ColorDto(value = this.longToHexColor())
}

private fun GradientThemeColors.toDto(): GradientColorsDto {
    return GradientColorsDto(
        startColor = this.medium?.longToHexColor(),
        endColor = this.strong?.longToHexColor(),
        rotation = this.degrees
    )
}

private fun Long.toTextColorDto(): TextColorDto {
    return TextColorDto(text = this.toDto())
}

private fun Long.toBackgroundColorDto(): BackgroundColorDto {
    return BackgroundColorDto(background = this.toDto())
}

private fun GradientThemeColors.toGradientBackgroundColorDto(): GradientBackgroundColorDto {
    return GradientBackgroundColorDto(background = this.toDto())
}

private fun BackgroundWithTextThemeColors.toDto(): BackgroundWithTextColorsDto {
    return BackgroundWithTextColorsDto(
        background = this.background.toDto(),
        text = this.text.toDto()
    )
}

private fun BackgroundGradientWithTextThemeColors.toDto(): BackgroundGradientWithTextColorsDto {
    return BackgroundGradientWithTextColorsDto(
        background = this.background.toDto(),
        text = this.text.toDto()
    )
}

private fun BackgroundWithBorderedTextThemeColors.toDto(): BackgroundWithBorderedTextColorsDto {
    return BackgroundWithBorderedTextColorsDto(
        background = this.background.toDto(),
        text = this.text.toDto(),
        border = this.border.toDto()
    )
}

private fun SemanticThemeColors.toDto(): SemanticColorsDto {
    return SemanticColorsDto(
        success = this.success.toDto(),
        error = this.error.toDto()
    )
}

private fun ReactionPanelThemeColors.toDto(): ReactionPanelColorsDto {
    return ReactionPanelColorsDto(
        default = this.default.toDto(),
        action = this.action.toTextColorDto(),
        inverse = this.inverse.toBackgroundColorDto()
    )
}

private fun TimerThemeColors.toDto(): TimerColorsDto {
    return TimerColorsDto(
        background = this.background.toDto(),
        start = this.start.toDto(),
        middle = this.middle.toDto(),
        end = this.end.toDto()
    )
}

private fun ShadeThemeColors.toDto(): ShadeColorsDto {
    return ShadeColorsDto(
        white = this.white.toDto(),
        black = this.black.toDto()
    )
}

private fun LeaderboardComponentThemeColors.toDto(): LeaderboardComponentColorsDto {
    return LeaderboardComponentColorsDto(
        default = this.default.toDto(),
        selected = this.selected.toDto()
    )
}

private fun LeaderboardThemeColors.toDto(): LeaderboardColorsDto {
    return LeaderboardColorsDto(
        standard = this.standard.toDto(),
        vip = this.vip.toDto()
    )
}

private fun NavBarThemeColors.toDto(): NavBarColorsDto {
    return NavBarColorsDto(
        default = this.default.toDto(),
        selected = this.selected.toDto()
    )
}

private fun PercentageComponentThemeColors.toDto(): PercentageComponentColorsDto {
    return PercentageComponentColorsDto(
        background = this.background.toDto(),
        text = this.text.toDto(),
        bar = this.bar.toDto()
    )
}

private fun AnswerTileComponentThemeColors.toDto(): AnswerTileComponentColorsDto {
    return AnswerTileComponentColorsDto(
        background = this.background.toDto(),
        text = this.text.toDto(),
        percentageBackground = this.percentageBackground.toDto()
    )
}

private fun AnswerTileThemeColors.toDto(): AnswerTileColorsDto {
    return AnswerTileColorsDto(
        default = this.default.toDto(),
        body = this.body.toDto(),
        selected = this.selected.toDto(),
        success = this.success.toDto(),
        wrong = this.wrong.toDto(),
        winner = this.winner.toDto(),
        imagePlaceHolder = this.imagePlaceHolder.toBackgroundColorDto(),
        bodySupporting = this.bodySupporting.toBackgroundColorDto(),
        percentage = this.percentage.toDto()
    )
}

private fun ButtonThemeColors.toDto(): ButtonColorsDto {
    return ButtonColorsDto(
        primary = this.primary.toDto(),
        secondary = this.secondary.toDto(),
        tertiary = this.tertiary.toDto(),
        cta = this.cta.toDto(),
        expand = this.expand.toDto(),
        danger = this.danger.toDto(),
        announcement = this.announcement.toDto(),
        share = this.share.toDto(),
        tabNavigation = this.tabNavigation.toDto()
    )
}

private fun InfoPillThemeColors.toDto(): InfoPillColorsDto {
    return InfoPillColorsDto(
        default = this.default.toDto(),
        action = this.action.toTextColorDto(),
        semantic = this.semantic.toDto()
    )
}

private fun VipThemeColors.toDto(): VipColorsDto {
    return VipColorsDto(
        default = this.default.toDto(),
        accent = this.accent.toDto()
    )
}

private fun FloatingPanelThemeColors.toDto(): FloatingPanelColorsDto {
    return FloatingPanelColorsDto(
        default = this.default.toDto(),
        vip = this.vip.toDto(),
        accent = this.accent.toDto(),
        banner = this.banner.toDto(),
        friends = this.friends.toDto(),
        profile = this.profile.toBackgroundColorDto(),
        actionSheet = this.actionSheet.toBackgroundColorDto(),
        toggleSwitch = this.toggleSwitch.toBackgroundColorDto(),
        navBar = this.navBar.toBackgroundColorDto(),
        icons = this.icon.toBackgroundColorDto(),
        border = this.border.toBackgroundColorDto(),
        inverse = this.inverse.toBackgroundColorDto(),
        transparentBackDrop = this.transparentBackDrop.toBackgroundColorDto(),
        linkButton = this.linkButton.toTextColorDto(),
        muted = this.muted.toTextColorDto(),
        semantic = this.semantic.toDto(),
        textField = this.textField.toBackgroundColorDto(),
        mobileOverlay = this.mobileOverlay.toBackgroundColorDto()
    )
}

private fun AccentThemeColors.toDto(): AccentColorsDto {
    return AccentColorsDto(
        default = this.default.toDto(),
        warning = this.warning.toDto(),
        muted = this.muted.toDto()
    )
}

private fun StarRatingBuffThemeColors.toDto(): StarRatingBuffColorsDto {
    return StarRatingBuffColorsDto(
        default = this.starBackground.toGradientBackgroundColorDto(),
        backdrop = this.starBackdrop.toBackgroundColorDto()
    )
}

private fun SliderBuffThemeColors.toDto(): SliderBuffColorsDto {
    return SliderBuffColorsDto(
        default = this.sliderBackgroundGradient.toGradientBackgroundColorDto(),
        backdrop = this.sliderBackdrop.toBackgroundColorDto(),
        pill = this.sliderPill.toDto(),
        pillPercentage = this.sliderPillPercentageText.toTextColorDto()
    )
}

private fun BuffThemeColors.toDto(): BuffColorsDto {
    return BuffColorsDto(
        default = this.default.toDto(),
        inverse = this.inverse.toBackgroundColorDto()
    )
}

private fun StreamWinnersVipThemeColors.toDto(): StreamWinnersVipColorsDto {
    return StreamWinnersVipColorsDto(
        label = this.label.toDto(),
        pill = this.pill.toDto(),
        default = this.default.toDto(),
        inverse = this.inverse.toBackgroundColorDto()
    )
}

private fun StreamWinnersDefaultThemeColors.toDto(): StreamWinnersDefaultColorsDto {
    return StreamWinnersDefaultColorsDto(
        patterns = this.patterns.toBackgroundColorDto(),
        pill = this.pill.toDto(),
        default = this.default.toDto(),
        inverse = this.inverse.toBackgroundColorDto()
    )
}

private fun StreamWinnersThemeColors.toDto(): StreamWinnersColorsDto {
    return StreamWinnersColorsDto(
        default = this.default.toDto(),
        vip = this.vip.toDto()
    )
}

private fun ChatPanelDefaultThemeColors.toDto(): ChatPanelDefaultColorsDto {
    return ChatPanelDefaultColorsDto(
        scroller = this.scroller.toDto(),
        text = this.text.toDto(),
        background = this.background.toDto(),
        time = this.time.toDto(),
        overlay = this.overlay.toDto()
    )
}

private fun ChatBoxThemeColors.toDto(): ChatBoxColorsDto {
    return ChatBoxColorsDto(
        text = this.text.toDto(),
        background = this.background.toDto(),
        disabled = this.disabled.toDto()
    )
}

private fun ChatPanelThemeColors.toDto(): ChatPanelColorsDto {
    return ChatPanelColorsDto(
        chatBox = this.chatBox.toDto(),
        default = this.default.toDto()
    )
}

internal fun ThemeColors.toDto(): ThemeColorsDto {
    return ThemeColorsDto(
        buff = this.buff.toDto(),
        slider = this.buff.slider.toDto(),
        star = this.buff.starRating.toDto(),
        floatingPanel = this.floatingPanel.toDto(),
        pointsDeck = PointsDeckColorsDto(
            default = this.pointsDeck.toDto()
        ),
        infoPill = this.infoPill.toDto(),
        button = this.button.toDto(),
        answerTile = this.answerTile.toDto(),
        navBar = this.navBar.toDto(),
        leaderboard = this.leaderboard.toDto(),
        shades = this.shades.toDto(),
        timer = this.timer.toDto(),
        reactionPanel = this.reactionPanel.toDto(),
        streamWinners = this.streamWinners.toDto(),
        chatPanel = this.chatPanel.toDto()
    )
}

fun String.hexToLongColor(): Long {
    return when (this.length) {
        9 -> {
            val color = this.substring(1)
            val reorderedColor = color.takeLast(2) + color.dropLast(2)
            reorderedColor.toLong(16)
        }
        7 -> {
            val color = this.substring(1)
            val fullColor = "FF$color"
            fullColor.toLong(16)
        }
        else -> {
            throw IllegalArgumentException("Unsupported color format")
        }
    }
}

fun Long.longToHexColor(): String {
    val colorString = this.toString(16).padStart(8, '0')
    val alpha = colorString.take(2)
    val color = colorString.drop(2)

    return when (alpha) {
        "ff", "FF" -> "#$color"
        else -> "#$color$alpha"
    }
}