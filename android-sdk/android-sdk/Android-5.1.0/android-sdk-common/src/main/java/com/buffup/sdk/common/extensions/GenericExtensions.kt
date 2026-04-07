package com.buffup.sdk.common.extensions

internal inline fun <reified T> Any?.unsafeCastIfNotNull() = this?.let { this as T }
