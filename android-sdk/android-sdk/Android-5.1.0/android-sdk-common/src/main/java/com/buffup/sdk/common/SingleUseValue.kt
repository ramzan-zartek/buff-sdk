package com.buffup.sdk.common

class SingleUseValue<T>(private val value: T) {

    var isAlreadyUsed: Boolean = false

    fun peakValue(): T {
        return value
    }

    fun valueOrNull(): T? {
        return if (isAlreadyUsed) {
            null
        } else {
            isAlreadyUsed = true
            value
        }
    }

    fun value(f: (T) -> Unit) {
        valueOrNull()?.let { f(it) }
    }
}

fun <T> T.toSingleUseValue() = SingleUseValue(this)