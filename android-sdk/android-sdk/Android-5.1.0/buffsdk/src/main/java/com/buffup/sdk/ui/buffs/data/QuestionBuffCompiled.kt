package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language

internal class QuestionBuffCompiled(
    attributes: DefaultBuffAttributes,
    metadata: BuffMetadata,
    data: QuestionContent,
) : BuffCompiled<DefaultBuffAttributes, QuestionContent, DefaultCompilerParams, QuestionCompiled>(
    attributes = attributes,
    metadata = metadata,
    data = data,
) {
    override fun clone() = QuestionBuffCompiled(
        attributes = attributes.copy(),
        metadata = metadata.copy(),
        data = data.copy(),
    )

    @Composable
    override fun assemble(params: DefaultCompilerParams): QuestionCompiled {
        return QuestionBuffCompiler.assemble(builder = this, params = params)
    }

    override fun author(): String? = _compiled?.author?.text
    override fun isAnswerCorrect(): Boolean = false
    override fun compiledOptions(): List<BuffAnswerCompiled>? = _compiled?.answers
    override fun optionsCount(): Int = data.answers.size
    override fun question(): String = _compiled?.question?.text ?: super.question()
    override fun questionStatus(): QuestionStatus = _compiled?.status ?: QuestionStatus.QUESTION
}

internal data class QuestionCompiled(
    override val language: Language,
    val shouldAnimate: Boolean,
    val status: QuestionStatus,
    val headerBadges: List<Badge>,
    val sponsor: Sponsor?,
    val author: Localisation?,
    val question: Localisation,
    val answers: List<BuffAnswerCompiled>,
) : CompilerResult()

private object QuestionBuffCompiler {
    @Composable
    fun assemble(
        builder: QuestionBuffCompiled,
        params: DefaultCompilerParams,
    ): QuestionCompiled {
        val answerParams = BuffAnswerCompilerParams(
            language = params.language,
            attributes = builder.attributes,
            metadata = builder.metadata,
            engagement = builder.data.engagement,
            vote = builder.data.vote,
        )
        val allPointsZero = builder.data.answers.none { it.points > 0 }
        val answers = builder.data.answers.map { answer ->
            BuffAnswerCompiler.assemble(answerParams, answer, allPointsZero, params.allowGamePoints)
        }
        return QuestionCompiled(
            language = params.language,
            shouldAnimate = answers.firstOrNull()?.result?.shouldAnimate == true,
            status = QuestionStatus.QUESTION,
            headerBadges = answers.generateHeaderBadges(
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
