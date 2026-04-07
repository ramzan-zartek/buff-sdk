package com.buffup.sdk.models.themes

internal data class ThemeData(
    val name: String,
    val lightColors: ThemeColors,
    val fonts: Fonts
) {
    companion object {
        internal val Default = ThemeData(
            name = "SportBuff",
            lightColors = ThemeColors(
                BuffThemeColors(
                    default = BackgroundGradientWithTextThemeColors(
                        background = GradientThemeColors(
                            weak = null,
                            medium = 0xCCF7F8F9,
                            strong = 0xCCF7F8F9,
                            degrees = 72.0219F
                        ),
                        text = 0xFF191D23
                    ),
                    slider = SliderBuffThemeColors(
                        sliderBackgroundGradient = GradientThemeColors(
                            weak = null,
                            medium = 0xFF6183E4,
                            strong = 0xFF173EAD,
                            degrees = 242.5577F
                        ),
                        sliderPill = BackgroundWithTextThemeColors(
                            background = 0xFFFFFFFF,
                            text = 0xFF000000
                        ),
                        sliderBackdrop = 0xFFE0E0E0,
                        sliderPillPercentageText = 0xFFFFFFFF
                    ),
                    starRating = StarRatingBuffThemeColors(
                        starBackground = GradientThemeColors(
                            weak = null,
                            medium = 0xFFFBBF24,
                            strong = 0xFFD97706,
                            degrees = 138.94519F
                        ),
                        starBackdrop = 0xFFA0ABBB
                    ),
                    inverse = 0xFF191D23
                ),
                button = ButtonThemeColors(
                    primary = BackgroundWithTextThemeColors(
                        background = 0xFF1D4ED8,
                        text = 0xFFFFFFFF
                    ),
                    secondary = BackgroundWithTextThemeColors(
                        background = 0xFFF0F3F7,
                        text = 0xFF191D23
                    ),
                    tertiary = BackgroundWithTextThemeColors(
                        background = 0xFF08274F,
                        text = 0xFFFFFFFF
                    ),
                    cta = BackgroundWithTextThemeColors(
                        background = 0xFFFFFFFF,
                        text = 0xFF191D23
                    ),
                    expand = BackgroundWithTextThemeColors(
                        background = 0xFF08274F,
                        text = 0xFFFFFFFF
                    ),
                    danger = BackgroundWithTextThemeColors(
                        background = 0xFFDC2626,
                        text = 0xFFDC2626
                    ),
                    announcement = BackgroundWithTextThemeColors(
                        background = 0xFF08274F,
                        text = 0xFF08274F
                    ),
                    share = BackgroundWithTextThemeColors(
                        background = 0xFF1977D4,
                        text = 0xFF1977D4
                    ),
                    tabNavigation = BackgroundWithTextThemeColors(
                        background = 0xFFF7F8FA,
                        text = 0xFF191C1F
                    ),
                ),
                navBar = NavBarThemeColors(
                    selected = BackgroundWithTextThemeColors(
                        background = 0xFF08274F,
                        text = 0xFFFFFFFF
                    ),
                    default = BackgroundWithTextThemeColors(
                        background = 0xFFE1E4E8,
                        text = 0xFF091B32
                    ),
                ),
                pointsDeck = BackgroundGradientWithTextThemeColors(
                    background = GradientThemeColors(
                        weak = null,
                        strong = 0xFFEEEFF0,
                        medium = 0xFFEEEFF0,
                        degrees = 45F
                    ),
                    text = 0xFF191D23
                ),
                infoPill = InfoPillThemeColors(
                    default = BackgroundGradientWithTextThemeColors(
                        background = GradientThemeColors(
                            weak = null,
                            strong = 0xFFEEEFF0,
                            medium = 0xFFEEEFF0,
                            degrees = 45F
                        ),
                        text = 0xFF191D23
                    ),
                    action = 0xFF1D4ED8,
                    semantic = SemanticThemeColors(
                        success = 0xFF10B981,
                        error = 0xFFDC2626
                    )
                ),
                answerTile = AnswerTileThemeColors(
                    default = BackgroundWithTextThemeColors(
                        background = 0xFF191D23,
                        text = 0xFFFFFFFF
                    ),
                    body = BackgroundWithTextThemeColors(
                        background = 0xFFD1D6DE,
                        text = 0xFF191D23
                    ),
                    selected = AnswerTileComponentThemeColors(
                        background = 0xFF1D4ED8,
                        text = 0xFFFFFFFF,
                        percentageBackground = 0xFF191D23
                    ),
                    success = AnswerTileComponentThemeColors(
                        background = 0xFF138761,
                        text = 0xFFFFFFFF,
                        percentageBackground = 0xFF191D23
                    ),
                    wrong = AnswerTileComponentThemeColors(
                        background = 0xFFDC2626,
                        text = 0xFFFFFFFF,
                        percentageBackground = 0xFF191D23
                    ),
                    winner = AnswerTileComponentThemeColors(
                        background = 0xFFFED851,
                        text = 0xFF000000,
                        percentageBackground = 0xFFFFFFFF
                    ),
                    imagePlaceHolder = 0xFF323A46,
                    bodySupporting = 0xFFFFFFFF,
                    percentage = PercentageComponentThemeColors(
                        background = 0xFF191D23,
                        text = 0xFFFFFFFF,
                        bar = 0xFF1D4ED8
                    )
                ),
                shades = ShadeThemeColors(
                    white = 0xFFFFFFFF,
                    black = 0xFF000000
                ),
                floatingPanel = FloatingPanelThemeColors(
                    default = BackgroundGradientWithTextThemeColors(
                        background = GradientThemeColors(
                            weak = null,
                            medium = 0xCCF7F8F9,
                            strong = 0xCCF7F8F9,
                            degrees = 45F
                        ),
                        text = 0xFF191D23
                    ),
                    vip = VipThemeColors(
                        default = BackgroundGradientWithTextThemeColors(
                            background = GradientThemeColors(
                                weak = null,
                                medium = 0xCCEFDEC5,
                                strong = 0xCCE3E3BD,
                                degrees = 4F
                            ),
                            text = 0xFF191D23
                        ),
                        accent = BackgroundWithTextThemeColors(
                            background = 0xFF562B99,
                            text = 0xFFFFFFFF
                        )
                    ),
                    accent = AccentThemeColors(
                        default = BackgroundWithTextThemeColors(
                            background = 0xFF1D4ED8,
                            text = 0xFFFFFFFF
                        ),
                        warning = BackgroundWithTextThemeColors(
                            background = 0xFFF7A600,
                            text = 0xFF191D23
                        ),
                        muted = BackgroundWithTextThemeColors(
                            background = 0xFF98A0A8,
                            text = 0xFF2C2E30
                        ),
                    ),
                    banner = BackgroundWithTextThemeColors(
                        background = 0xFFB8C0CC,
                        text = 0xFF191D23
                    ),
                    friends = BackgroundWithTextThemeColors(
                        background = 0xFFD1D6DE,
                        text = 0xFF191D23
                    ),
                    profile = 0xFFE9EAF0,
                    actionSheet = 0xFFD5D8DB,
                    toggleSwitch = 0xFFE1E4E8,
                    navBar = 0xFFDFE2E5,
                    icon = 0xFF191D23,
                    border = 0xFF717985,
                    inverse = 0xFF191D23,
                    transparentBackDrop = 0x66191D23,
                    linkButton = 0xFF1D4ED8,
                    muted = 0xFF828B99,
                    semantic = SemanticThemeColors(
                        success = 0xFF138761,
                        error = 0xFFDC2626
                    ),
                    textField = 0x1AECF0F8,
                    mobileOverlay = 0x1A6A6C70
                ),
                leaderboard = LeaderboardThemeColors(
                    standard = LeaderboardComponentThemeColors(
                        default = BackgroundWithTextThemeColors(
                            background = 0xFFF2F3F5,
                            text = 0xFF586069
                        ),
                        selected = BackgroundWithTextThemeColors(
                            background = 0xFF0F2D54,
                            text = 0xFFFFFFFF
                        )
                    ),
                    vip = LeaderboardComponentThemeColors(
                        default = BackgroundWithTextThemeColors(
                            background = 0xFF9147FF,
                            text = 0xFFFFFFFF
                        ),
                        selected = BackgroundWithTextThemeColors(
                            background = 0xFF6632B2,
                            text = 0xFFFFFFFF
                        )
                    )
                ),
                timer = TimerThemeColors(
                    background = 0xFFD1D6DE,
                    start = 0xFFD1D6DE,
                    middle = 0xFFEC990B,
                    end = 0xFFD52525
                ),
                reactionPanel = ReactionPanelThemeColors(
                    default = BackgroundGradientWithTextThemeColors(
                        background = GradientThemeColors(
                            weak = null,
                            medium = 0xDBF7F8F9,
                            strong = 0xDBF7F8F9,
                            degrees = 45F
                        ),
                        text = 0xFFB8B8B8
                    ),
                    action = 0xFF409CFF,
                    inverse = 0xFF191D23
                ),
                streamWinners = StreamWinnersThemeColors(
                    default = StreamWinnersDefaultThemeColors(
                        patterns = 0x1A191D23,
                        pill = BackgroundWithTextThemeColors(
                            background = 0xFFFFFFFF,
                            text = 0xFF000000
                        ),
                        default = BackgroundGradientWithTextThemeColors(
                            background = GradientThemeColors(
                                weak = null,
                                medium = 0xCCF7F8F9,
                                strong = 0xCCF7F8F9,
                                degrees = 45F
                            ),
                            text = 0xFF191D23
                        ),
                        inverse = 0x1A191D23
                    ),
                    vip = StreamWinnersVipThemeColors(
                        label = BackgroundWithBorderedTextThemeColors(
                            background = 0xFF273544,
                            border = 0xFF3D4957,
                            text = 0xFFE7EAEE
                        ),
                        pill = BackgroundWithTextThemeColors(
                            background = 0xFFFFFFFF,
                            text = 0xFF000000
                        ),
                        default = BackgroundGradientWithTextThemeColors(
                            background = GradientThemeColors(
                                weak = null,
                                medium = 0xCCE3E3BD,
                                strong = 0xCCEFDEC5,
                                degrees = 45F
                            ),
                            text = 0xFF191D23
                        ),
                        inverse = 0x1A191D23
                    )
                ),
                chatPanel = ChatPanelThemeColors(
                    chatBox = ChatBoxThemeColors(
                        text = 0xFF191D23,
                        background = 0xFFFFFFFF,
                        disabled = 0xFF959DA5
                    ),
                    default = ChatPanelDefaultThemeColors(
                        scroller = 0xFF191D23,
                        text = 0xFF191D23,
                        background = GradientThemeColors(
                            weak = null,
                            medium = 0xCCF7F8F9,
                            strong = 0xCCF7F8F9,
                            degrees = 72.0219F
                        ),
                        time = 0xFF191D23,
                        overlay = 0xFFF7F8F9
                    )
                )
            ),
            fonts = Fonts(
                font1 = FontData(
                    name = "Open Sans",
                    regular = FontProperties.createDefault("Regular"),
                    semiBold = FontProperties.createDefault("SemiBold"),
                    bold = FontProperties.createDefault("Bold"),
                    isDefaultFont = true
                ),
                font2 = FontData(
                    name = "Open Sans",
                    regular = FontProperties.createDefault("Regular"),
                    semiBold = FontProperties.createDefault("SemiBold"),
                    bold = FontProperties.createDefault("Bold"),
                    isDefaultFont = true
                )
            )
        )
    }
}
