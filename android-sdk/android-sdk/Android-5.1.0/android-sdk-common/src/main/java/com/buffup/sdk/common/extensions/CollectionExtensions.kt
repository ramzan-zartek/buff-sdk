package com.buffup.sdk.common.extensions

internal fun <E, C : Collection<E>> C?.takeIfNotEmpty(): C? = takeUnless { it.isNullOrEmpty() }
