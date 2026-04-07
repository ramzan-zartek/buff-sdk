package com.buffup.sdk.domain.model.globalchat

internal class SlowModeLimitReachedException(
    val secondsLeft: Long
): Exception()