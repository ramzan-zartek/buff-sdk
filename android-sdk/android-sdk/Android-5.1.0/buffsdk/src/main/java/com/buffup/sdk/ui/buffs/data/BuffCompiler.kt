package com.buffup.sdk.ui.buffs.data

import com.buffup.sdk.models.common.Language

internal abstract class CompilerParams {
    abstract val language: Language
    abstract val allowGamePoints: Boolean
}

internal data class DefaultCompilerParams(
    override val language: Language,
    override val allowGamePoints: Boolean
) : CompilerParams()

internal abstract class CompilerResult {
    abstract val language: Language
}
