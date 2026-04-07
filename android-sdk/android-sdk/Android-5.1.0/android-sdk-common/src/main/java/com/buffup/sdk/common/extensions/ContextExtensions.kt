package com.buffup.sdk.common.extensions

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.DimenRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.FragmentManager
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.common.resources.StringResHelper

/**
 *
 */
internal fun Context.findFragmentManager(): FragmentManager? {
    return when (this) {
        is AppCompatActivity -> supportFragmentManager
        is ContextThemeWrapper -> baseContext.findFragmentManager()
        else -> null
    }
}

fun Context.dpToPx(dp: Int): Int {
    return (dp * resources.displayMetrics.density).toInt()
}

fun Context.copyToClipboard(text: CharSequence) {
    val clipboard = this.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Invite Code", text)
    clipboard.setPrimaryClip(clip)
}

fun Context.getDimen(@DimenRes resId: Int) = resources.getDimensionPixelSize(resId)

tailrec fun Context.getActivity(): Activity? = this as? Activity
    ?: (this as? ContextWrapper)?.baseContext?.getActivity()

internal fun Context.getDynamicString(@StringRes id: Int): String {
    return KoinSDKComponent.instance().get<StringResHelper>().getString(id)
}

internal fun Context.getDynamicString(@StringRes id: Int, vararg formatArgs: Any): String {
    return KoinSDKComponent.instance().get<StringResHelper>().getString(id, *formatArgs)
}