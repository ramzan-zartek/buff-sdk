package com.buffup.sdk.ui.buffs.data

internal interface AnswerableBuff {
    fun isAnswerCorrect(): Boolean
    fun compiledOptions(): List<BuffAnswerCompiled>?
    fun optionsCount(): Int
    fun question(): String
    fun questionStatus(): QuestionStatus
}

internal enum class QuestionStatus {
    QUESTION,
    NEUTRAL;
}
