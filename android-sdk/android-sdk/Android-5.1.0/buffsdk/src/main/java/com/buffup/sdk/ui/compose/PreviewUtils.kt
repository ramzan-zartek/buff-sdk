package com.buffup.sdk.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.buffup.sdk.common.Constants
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.LocalisationText
import com.buffup.sdk.data.api.models.voteable.LocalisationTextColored
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.buffs.data.*
import org.joda.time.DateTime
import org.koin.core.component.KoinComponent
import java.util.*

internal object PreviewUtils {
    internal fun <T> getDummyInstance() = Any() as T
    internal fun getPreviewKoinComponent() = object : KoinComponent {}

    @Composable
    internal fun getDummyUser() = AuthUserAccount(
        displayName = "RSanchez70",
        avatarURL = "https://buffup-api-staging.s3.eu-west-1.amazonaws.com" +
                "/clients/6/authors/%25%21d%28string%3Dec8f2d79-fcf6-4ac4-975f-" +
                "50b85c06354f%29/photo/original.png",
    )

    @Composable
    internal fun getAnnouncementBuffCompiled(): AnnouncementBuffCompiled {
        TODO()
    }

    @Composable
    internal fun getBuffAnswerState(): BuffAnswerCompiled {
        TODO()
    }

    @Composable
    internal fun getQuestionBuffCompiled(): QuestionBuffCompiled {
        TODO()
    }

    @Composable
    internal fun getRatingBuffCompiled(): RatingBuffCompiled {
        TODO()
    }

    @Composable
    internal fun getSliderBuffCompiled(): SliderBuffCompiled {
        return SliderBuffCompiled(
            attributes = DefaultBuffAttributes(
                displayDurationSeconds = 15,
                voteDurationSeconds = 15,
                summaryDurationSeconds = 8,
                resultsDurationSeconds = 8,
                closesAt = DateTime.now(),
                opensAt = DateTime.now(),
                participationPoints = 100,
                resolvesAt = DateTime.now(),
                showTimer = false,
                showCloseButton = true,
                openedAtSeconds = 1,
                closedAtSeconds = 1,
                resolvedAtSeconds = 1,
                layout = Layout.HORIZONTAL
            ),
            metadata = BuffMetadata(
                gameId = UUID.randomUUID().toString(),
                buffId = UUID.randomUUID().toString(),
                buffStatus = BuffStatus.QUESTION,
                buffType = BuffType.SLIDER,
                priority = 1,
                isVod = false
            ),
            data = SliderContent(
                engagement = null,
                vote = null,
                answers = listOf<BuffAnswerContent>(
                    BuffAnswerContent(
                        answerId = UUID.randomUUID().toString(),
                        option = listOf<LocalisationTextColored>(
                            LocalisationTextColored(
                                language = Constants.Language.Fallback,
                                text = "Option A",
                                imageUrl = "https://qa-assets-ab25cb49c3b1bc81.s3.amazonaws.com/" +
                                        "assets/answer-tile/fde38956-3d35-4e37-9172-ebeff0eee214.png",
                                imageAltText = "",
                                linkTarget = null,
                                backgroundColor = null,
                                textColor = null
                            )
                        ),
                        points = 100,
                        isCorrect = false,
                        votesCounted = 0,
                        backgroundColor = null,
                        foregroundColor = null,
                    ),
                    BuffAnswerContent(
                        answerId = UUID.randomUUID().toString(),
                        option = listOf<LocalisationTextColored>(
                            LocalisationTextColored(
                                language = Constants.Language.Fallback,
                                text = "Option B",
                                imageUrl = "https://qa-assets-ab25cb49c3b1bc81.s3.amazonaws.com/" +
                                        "assets/answer-tile/0e8dee62-c405-4d84-94a7-0f9a6ebc0c31.png",
                                imageAltText = "",
                                linkTarget = null,
                                backgroundColor = null,
                                textColor = null
                            )
                        ),
                        points = 100,
                        isCorrect = false,
                        votesCounted = 0,
                        backgroundColor = null,
                        foregroundColor = null,
                    ),
                    BuffAnswerContent(
                        answerId = UUID.randomUUID().toString(),
                        option = listOf<LocalisationTextColored>(
                            LocalisationTextColored(
                                language = Constants.Language.Fallback,
                                text = "Option C",
                                imageUrl = "https://qa-assets-ab25cb49c3b1bc81.s3.amazonaws.com/" +
                                        "assets/answer-tile/0e8dee62-c405-4d84-94a7-0f9a6ebc0c31.png",
                                imageAltText = "",
                                linkTarget = null,
                                backgroundColor = null,
                                textColor = null
                            )
                        ),
                        points = 100,
                        isCorrect = false,
                        votesCounted = 0,
                        backgroundColor = null,
                        foregroundColor = null,
                    ),
                    BuffAnswerContent(
                        answerId = UUID.randomUUID().toString(),
                        option = listOf<LocalisationTextColored>(
                            LocalisationTextColored(
                                language = Constants.Language.Fallback,
                                text = "Option D",
                                imageUrl = "https://qa-assets-ab25cb49c3b1bc81.s3.amazonaws.com/" +
                                        "assets/answer-tile/0e8dee62-c405-4d84-94a7-0f9a6ebc0c31.png",
                                imageAltText = "",
                                linkTarget = null,
                                backgroundColor = null,
                                textColor = null
                            )
                        ),
                        points = 100,
                        isCorrect = false,
                        votesCounted = 0,
                        backgroundColor = null,
                        foregroundColor = null,
                    ),
                ),
                timeToResolve = 15,
                headerBadge = null,
                sponsor = emptyList(),
                author = listOf<Localisation> (
                    LocalisationText(
                        language = Constants.Language.Fallback,
                        text = "BBC Sport",
                        imageUrl = "https://qa-assets-ab25cb49c3b1bc81.s3.amazonaws.com/" +
                                "assets/author/a3c0e9a9-f833-448f-b8a8-2752b7c35608.png",
                        imageAltText = "Author",
                        linkTarget = null
                    ),
                ),
                question = listOf<Localisation> (
                    LocalisationText(
                        language = Constants.Language.Fallback,
                        text = "Kane fires over. Your thoughts",
                        imageUrl = null,
                        imageAltText = "",
                        linkTarget = null
                    ),
                ),
            ),
        )
    }

    @Composable
    internal fun getStreamWinnerCompiled(): StreamWinnerBuffCompiled {
        return StreamWinnerBuffCompiled(
            attributes = DefaultBuffAttributes(
                displayDurationSeconds = 60,
                voteDurationSeconds = 60,
                summaryDurationSeconds = 60,
                resultsDurationSeconds = 60,
                closesAt = DateTime.now(),
                opensAt = DateTime.now(),
                participationPoints = 20,
                resolvesAt = DateTime.now(),
                showTimer = false,
                showCloseButton = true,
                openedAtSeconds = 1,
                closedAtSeconds = 1,
                resolvedAtSeconds = 1,
                layout = Layout.HORIZONTAL
            ),
            metadata = BuffMetadata(
                gameId = UUID.randomUUID().toString(),
                buffId = UUID.randomUUID().toString(),
                buffStatus = BuffStatus.STREAM_WINNER_ANNOUNCEMENT,
                buffType = BuffType.STREAM_WINNER_ANNOUNCEMENT,
                priority = 1,
                isVod = true
            ),
            data = StreamWinnerContent(
                timeToResolve = 60,
                headerBadge = Badge(
                    prefix = ColoredText(
                        text = "test1",
                        color = Color.Black
                    ),
                    suffix = ColoredText(
                        text = "test2",
                        color = Color.Red
                    )
                ),
                sponsor = emptyList(),
                author = emptyList(),
                question = emptyList(),
                leaderboardId = ""
            )
        )
    }

    const val GROUP_DARK_THEME = "Dark Theme"
    const val GROUP_LIGHT_THEME = "Light Theme"
}
