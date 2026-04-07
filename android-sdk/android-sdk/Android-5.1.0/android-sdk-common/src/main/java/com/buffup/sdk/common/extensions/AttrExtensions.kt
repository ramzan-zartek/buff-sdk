package com.buffup.sdk.common.extensions

import android.content.res.TypedArray
import com.buffup.sdk.common.Constants.UNDEFINED

internal fun TypedArray.getResource(id: Int): Int? {
    return if (hasValue(id)) {
        val value = getResourceId(id, UNDEFINED)
        if (value == UNDEFINED) null
        else value
    } else null
}

internal fun TypedArray.getColor(id: Int): Int? {
    return if (hasValue(id)) {
        val value = getColor(id, UNDEFINED)
        if (value == UNDEFINED) null
        else value
    } else null
}

internal fun TypedArray.getDimensionPixelSize(id: Int): Int? {
    return if (hasValue(id)) {
        val value = getDimensionPixelSize(id, UNDEFINED)
        if (value == UNDEFINED) null
        else value
    } else null
}
