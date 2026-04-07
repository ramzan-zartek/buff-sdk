package com.buffup.sdk.ui.buffs.data

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language

internal typealias AnyBuffCompiled = BuffCompiled<*, *, *, *>

@Suppress("VariableNaming")
@SuppressLint("ComposableNaming")
internal sealed class BuffCompiled<Attributes : BaseBuffAttributes,
        Content : BuffContent, Params : CompilerParams, Result : CompilerResult>(
    val attributes: Attributes,
    val metadata: BuffMetadata,
    val data: Content,
) : BuffDefaults, AnswerableBuff {
    @Suppress("PropertyName")
    protected var _compiled: Result? = null
    val compiled: Result
        get() = _compiled ?: throw IllegalStateException(
            "Compiled instance must be build once before accessing"
        )
    val compiledOrNull: Result?
        get() = _compiled

    @Composable
    abstract fun assemble(params: Params): Result
    abstract fun clone(): BuffCompiled<Attributes, Content, Params, Result>

    protected fun generateDefaultParams(
        language: Language,
        allowGamePoints: Boolean = true
    ): DefaultCompilerParams = DefaultCompilerParams(
        language = language,
        allowGamePoints = allowGamePoints
    )

    open fun generateCompilerParams(
        language: Language,
        allowGamePoints: Boolean
    ): DefaultCompilerParams? = generateDefaultParams(
        language = language,
        allowGamePoints = allowGamePoints
    )

    @Composable
    fun buildWithParams(params: CompilerParams?) {
        @Suppress("UNCHECKED_CAST")
        val requiredParams = params as? Params ?: return
        buildInternal(params = requiredParams)
    }

    @Composable
    @Synchronized
    private fun buildInternal(params: Params) {
        if (_compiled == null || params.language != _compiled?.language) {
            _compiled = assemble(params = params)
        }
    }

    override fun author(): String? = null
    override fun timeToDisplay(): Int = data.timeToResolve
    override fun isAnswerCorrect(): Boolean = false
    override fun compiledOptions(): List<BuffAnswerCompiled>? = null
    override fun optionsCount(): Int = compiledOptions()?.size ?: 0
    override fun question(): String =
        data.question.takeIfNotEmpty()?.resolve(Constants.Language.Fallback)?.text.orEmpty()

    override fun questionStatus(): QuestionStatus = QuestionStatus.NEUTRAL

    override fun toString(): String {
        return "[" +
                "attributes=$attributes,\n" +
                "metadata=$metadata,\n" +
                "data=$data,\n" +
                "compiled=$_compiled" +
                "]"
    }

    internal companion object {
        internal const val API_CALL_DELAY = 1
        internal const val ANSWER_DELAY = 2
        internal const val ANIMATION_DELAY = 3
    }
}

@Suppress("UNCHECKED_CAST")
internal fun <T : AnyBuffCompiled> AnyBuffCompiled.safeCast(): T? = this as? T

internal fun <T : AnyBuffCompiled> AnyBuffCompiled.castOrThrow(): T =
    safeCast() ?: throw RuntimeException("${this::class.java.simpleName} cannot be casted")

internal fun AnyBuffCompiled.shouldShowLiveStats(): Boolean {
    return if (this is QuestionBuffCompiled) {
        (metadata.buffStatus == BuffStatus.QUESTION
                && (metadata.buffType == BuffType.POLL
                || metadata.buffType == BuffType.PREDICTION
                || metadata.buffType == BuffType.POPULAR_VOTE))
    } else {
        false
    }
}
