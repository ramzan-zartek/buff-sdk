package com.buffup.sdk.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.buffup.sdk.common.extensions.getActivity
import timber.log.Timber

object UriUtils {

    internal var openLinksExternally = false

    internal fun openWebsiteUrl(context: Context, url: String, inApp: Boolean = !openLinksExternally) {
        context.getActivity()?.let {
            try {
                val websiteUrl = url.lowercase()
                if (inApp) {
                    openCustomTabsUrl(it, websiteUrl)
                } else {
                    openBrowserIntent(context, websiteUrl)
                }
            } catch (ex: Exception) {
                Timber.e(ex)
            }
        }
    }

    private fun openCustomTabsUrl(context: Context, url: String) {
        val builder = CustomTabsIntent.Builder()
        val customTabsIntent = builder.build()
        customTabsIntent.launchUrl(context, Uri.parse(url))
    }

    private fun openBrowserIntent(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
