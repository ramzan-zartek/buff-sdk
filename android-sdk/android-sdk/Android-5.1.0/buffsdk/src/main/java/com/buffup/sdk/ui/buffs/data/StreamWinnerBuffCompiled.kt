package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buffup.sdk.common.LeaderBoardViewStandings
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.BuffMetadata
import com.buffup.sdk.models.buffs.DefaultBuffAttributes
import com.buffup.sdk.models.buffs.Sponsor
import com.buffup.sdk.models.buffs.StreamWinnerContent
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.theme.BuffTheme

internal class StreamWinnerBuffCompiled(
    attributes: DefaultBuffAttributes,
    metadata: BuffMetadata,
    data: StreamWinnerContent,
) : BuffCompiled<DefaultBuffAttributes, StreamWinnerContent, StreamWinnerCompilerParams, StreamWinnerCompiled>(
    attributes = attributes,
    metadata = metadata,
    data = data,
) {
    override fun clone() = StreamWinnerBuffCompiled(
        attributes = attributes.copy(),
        metadata = metadata.copy(),
        data = data.copy(),
    )

    @Composable
    override fun assemble(params: StreamWinnerCompilerParams): StreamWinnerCompiled {
        return StreamWinnerBuffCompiler.assemble(builder = this, params = params)
    }

    override fun generateCompilerParams(
        language: Language,
        allowGamePoints: Boolean,
    ): DefaultCompilerParams? = null

    fun generateCompilerParams(
        language: Language,
        standings: LeaderBoardViewStandings?,
        leaderBoardName: String
    ) = StreamWinnerCompilerParams(
        params = super.generateDefaultParams(language, true),
        standings = standings,
        leaderBoardName = leaderBoardName
    )
}

internal data class StreamWinnerCompiled(
    override val language: Language,
    val containerCardWidth: Dp,
    val sponsor: Sponsor?,
    val author: Localisation?,
    val winnerRankings: List<StandingUser>,
    val selfRanking: StandingUser,
    val isWinnerTileVisible: Boolean,
    val leaderboardName: String
) : CompilerResult()

internal data class StreamWinnerCompilerParams(
    override val language: Language,
    val standings: LeaderBoardViewStandings?,
    val leaderBoardName: String,
    override val allowGamePoints: Boolean = true
) : CompilerParams() {
    constructor(
        params: DefaultCompilerParams,
        standings: LeaderBoardViewStandings?,
        leaderBoardName: String,
    ) : this(
        language = params.language,
        standings = standings,
        leaderBoardName = leaderBoardName
    )
}

private object StreamWinnerBuffCompiler {
    @Composable
    fun assemble(
        builder: StreamWinnerBuffCompiled,
        params: StreamWinnerCompilerParams,
    ): StreamWinnerCompiled {
        val content = params.standings
        val winners = content ?: emptyList()
        val winnerRankings = winners.subList(0, WINNER_TO_SHOW.coerceAtMost(winners.size))
        val isWinnerTileVisible = !winnerRankings.any { it.currentUser }
        return StreamWinnerCompiled(
            language = params.language,
            containerCardWidth = BuffTheme.dimens.streamWinnerDimens.cardWidth,
            sponsor = builder.data.sponsor.takeIfNotEmpty()?.resolve(params.language),
            author = null,
            winnerRankings = winnerRankings,
            selfRanking = winners.find { it.currentUser } ?: winners.first(),
            isWinnerTileVisible = isWinnerTileVisible,
            leaderboardName = params.leaderBoardName
        )
    }

    private const val WINNER_TO_SHOW = 3
}
