package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.buffup.sdk.common.extensions.roundToDecimalPlaces
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.compose.buff.common.card.ExpandableValue
import com.buffup.sdk.ui.theme.BuffTheme

internal class RatingBuffCompiled(
    attributes: DefaultBuffAttributes,
    metadata: BuffMetadata,
    data: RatingContent,
) : BuffCompiled<DefaultBuffAttributes, RatingContent, DefaultCompilerParams, RatingCompiled>(
    attributes = attributes,
    metadata = metadata,
    data = data,
) {
    override fun clone() = RatingBuffCompiled(
        attributes = attributes.copy(),
        metadata = metadata.copy(),
        data = data.copy(),
    )

    @Composable
    override fun assemble(params: DefaultCompilerParams): RatingCompiled {
        return RatingBuffCompiler.assemble(builder = this, params = params)
    }

    override fun author(): String? = _compiled?.author?.text
    override fun isAnswerCorrect(): Boolean = false
    override fun compiledOptions(): List<BuffAnswerCompiled>? = _compiled?.ratings
    override fun optionsCount(): Int = data.ratings.size
    override fun question(): String = _compiled?.question?.text ?: super.question()
    override fun questionStatus(): QuestionStatus = QuestionStatus.QUESTION
}

internal data class RatingCompiled(
    override val language: Language,
    val shouldAnimate: Boolean,
    val containerCardWidth: ExpandableValue<Dp>,
    val headerBadges: List<Badge>,
    val sponsor: Sponsor?,
    val author: Localisation?,
    val question: Localisation,
    val ratings: List<BuffAnswerCompiled>,
    val isInteractive: Boolean,
    val averageRating: Float?,
) : CompilerResult()

private object RatingBuffCompiler {
    @Composable
    fun assemble(
        builder: RatingBuffCompiled,
        params: DefaultCompilerParams,
    ): RatingCompiled {
        val ratingParams = BuffAnswerCompilerParams(
            language = params.language,
            attributes = builder.attributes,
            metadata = builder.metadata,
            engagement = null,
            vote = builder.data.vote,
        )
        val ratings = builder.data.ratings.map { rating ->
            BuffAnswerCompiler.assemble(ratingParams, rating, true, params.allowGamePoints)
        }
        val averageRating: Float?
        if (builder.metadata.buffStatus == BuffStatus.QUESTION) averageRating = null
        else {
            // Formula
            // (1*a + 2*b + 3*c + 4*d + 5*e) / (R)
            // a = 1 star count
            // b = 2 start count
            // c = 3 start count
            // d = 4 star count
            // e = 5 star count
            // R = sum of counts (a+b+c+d+e)
            var sum = 0F
            var total = 0F
            builder.data.engagement?.perAnswer?.forEachIndexed { index, answer ->
                sum += answer.votesCounted
                total += (index + 1) * answer.votesCounted
            }
            val div = total / sum.coerceAtLeast(minimumValue = 1F)
            // Calculate to closest 0.5
            averageRating = div.roundToDecimalPlaces(decimals = 2)
        }
        return RatingCompiled(
            language = params.language,
            shouldAnimate = ratings.firstOrNull()?.result?.shouldAnimate == true,
            containerCardWidth = ExpandableValue(
                collapsed = BuffTheme.dimens.generalDimens.cardWidthLarge,
                expanded = BuffTheme.dimensForExpandedBuff.generalDimens.cardWidthLarge
            ),
            headerBadges = builder.data.headerBadge?.let { listOf(it) } ?: ratings.generateHeaderBadges(
                buffStatus = builder.metadata.buffStatus,
                buffType = builder.metadata.buffType,
                allowGamePoints = params.allowGamePoints
            ),
            sponsor = builder.data.sponsor.takeIfNotEmpty()?.resolve(params.language),
            author = builder.data.author?.resolve(params.language),
            question = builder.data.question.resolve(params.language),
            ratings = ratings,
            isInteractive = builder.metadata.buffStatus == BuffStatus.QUESTION,
            averageRating = averageRating,
        )
    }
}
