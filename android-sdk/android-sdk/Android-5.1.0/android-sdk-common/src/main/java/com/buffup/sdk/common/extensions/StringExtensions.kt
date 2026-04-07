package com.buffup.sdk.common.extensions

import android.graphics.Color
import android.util.Patterns
import androidx.core.graphics.toColorInt
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal fun String.toBuffColor() = Color.parseColor(this)

internal fun String?.toColorIntNonEmpty() = takeIf { !it.isNullOrBlank() }?.toColorInt()

internal fun String.getDecoded(): String {
    val enc = StandardCharsets.UTF_8.toString()
    return URLDecoder.decode(this, enc)
}

internal fun String.getEncoded(): String {
    val enc = StandardCharsets.UTF_8.toString()
    return URLEncoder.encode(this, enc)
}

fun String.toQueryMap(): Map<String, String> {
    return this.split("&").associate {
        val keyValue = it.split("=")
        keyValue[0] to keyValue[1]
    }
}

fun String?.withoutSpace(): String {
    if (this == null) return ""
    return this.filter { !it.isWhitespace() }
}

fun CharSequence.isEmailAddressValid(): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.insertEscapeCharacters(vararg delimiters: String = arrayOf("-")): String {
    var result = this
    delimiters.forEach {
        result = replace(it, "$it\u0000")
    }
    return result
}

internal fun <S : CharSequence> S.takeUnlessBlank(): S? = takeUnless { data -> data.isBlank() }
