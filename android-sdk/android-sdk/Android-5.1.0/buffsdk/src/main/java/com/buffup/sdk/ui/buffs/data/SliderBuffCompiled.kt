package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.compose.buff.common.card.ExpandableValue
import com.buffup.sdk.ui.theme.BuffTheme

internal class SliderBuffCompiled(
    attributes: DefaultBuffAttributes,
    metadata: BuffMetadata,
    data: SliderContent,
) : BuffCompiled<DefaultBuffAttributes, SliderContent, DefaultCompilerParams, SliderCompiled>(
    attributes = attributes,
    metadata = metadata,
    data = data,
) {
    override fun clone() = SliderBuffCompiled(
        attributes = attributes.copy(),
        metadata = metadata.copy(),
        data = data.copy(),
    )

    @Composable
    override fun assemble(params: DefaultCompilerParams): SliderCompiled {
        return SliderBuffCompiler.assemble(builder = this, params = params)
    }

    override fun author(): String? = _compiled?.author?.text
    override fun isAnswerCorrect(): Boolean = false
    override fun compiledOptions(): List<BuffAnswerCompiled>? = _compiled?.answers
    override fun optionsCount(): Int = data.answers.size
    override fun question(): String = _compiled?.question?.text ?: super.question()
    override fun questionStatus(): QuestionStatus = QuestionStatus.QUESTION
}

internal data class SliderCompiled(
    override val language: Language,
    val shouldAnimate: Boolean,
    val containerCardWidth: ExpandableValue<Dp>,
    val headerBadges: List<Badge>,
    val sponsor: Sponsor?,
    val author: Localisation?,
    val question: Localisation,
    val answers: List<BuffAnswerCompiled>,
) : CompilerResult()

private object SliderBuffCompiler {
    @Composable
    fun assemble(
        builder: SliderBuffCompiled,
        params: DefaultCompilerParams,
    ): SliderCompiled {
        val answerParams = BuffAnswerCompilerParams(
            language = params.language,
            attributes = builder.attributes,
            metadata = builder.metadata,
            engagement = builder.data.engagement,
            vote = builder.data.vote,
        )
        val answers = builder.data.answers.map { answer ->
            BuffAnswerCompiler.assemble(answerParams, answer, true, params.allowGamePoints)
        }
        return SliderCompiled(
            language = params.language,
            shouldAnimate = answers.firstOrNull()?.result?.shouldAnimate == true,
            containerCardWidth = ExpandableValue(
                collapsed = BuffTheme.dimens.generalDimens.cardWidthLarge,
                expanded = BuffTheme.dimensForExpandedBuff.generalDimens.cardWidthLarge
            ),
            headerBadges = builder.data.headerBadge?.let { listOf(it) } ?: answers.generateHeaderBadges(
                buffStatus = builder.metadata.buffStatus,
                buffType = builder.metadata.buffType,
                allowGamePoints = params.allowGamePoints
            ),
            sponsor = builder.data.sponsor.takeIfNotEmpty()?.resolve(params.language),
            author = builder.data.author?.resolve(params.language),
            question = builder.data.question.resolve(params.language),
            answers = answers,
        )
    }
}
