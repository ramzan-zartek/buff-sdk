package com.buffup.sdk.ui.compose.buff.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.rememberImagePainter
import com.buffup.sdk.common.UriUtils
import com.buffup.sdk.models.buffs.Sponsor
import com.buffup.sdk.ui.compose.common.SizeDp
import com.buffup.sdk.ui.compose.gifPainter

@Composable
internal fun SponsorComponent(
    sponsor: Sponsor,
    size: SizeDp,
) {
    val context = LocalContext.current
    Image(
        modifier = Modifier
            .clickable {
                sponsor.linkTarget?.let {
                    UriUtils.openWebsiteUrl(context, it)
                    sponsor.didClickLink = true
                }
            }
            .width(size.width)
            .height(size.height),
        painter = gifPainter(url = sponsor.imageUrl) {
            crossfade(true)
        },
        contentScale = ContentScale.Fit,
        contentDescription = "Sponsor image",
    )
}
