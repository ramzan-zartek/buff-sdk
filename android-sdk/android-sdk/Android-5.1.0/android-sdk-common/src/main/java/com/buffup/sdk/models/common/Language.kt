package com.buffup.sdk.models.common

import java.util.*

typealias Language = String

fun Language.getDisplayName(): String = Locale(this).let { it.getDisplayLanguage(it) } ?: ""