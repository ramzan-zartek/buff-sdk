package com.buffup.sdk.common.extensions

internal fun Long.naturalSum() = (2..this).fold(1L, Long::plus)
