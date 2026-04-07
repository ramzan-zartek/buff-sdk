package com.buffup.sdk.ui.compose.buff.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImagePainter

@Composable
internal fun ImageIconPlaceholder(
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    painter: AsyncImagePainter,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    contentDescription: String?,
    shouldDrawPlaceholder: (AsyncImagePainter) -> Boolean = {
        painter.state !is AsyncImagePainter.State.Success
    },
    placeholder: @Composable () -> Unit,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Image(
            modifier = imageModifier.then(Modifier.fillMaxSize()),
            painter = painter,
            contentScale = contentScale,
            alignment = alignment,
            contentDescription = contentDescription,
        )
        if (shouldDrawPlaceholder(painter)) {
            placeholder()
        }
    }
}

@Composable
internal fun IconPlaceholder(
    modifier: Modifier = Modifier,
    painter: Painter,
    contentDescription: String? = null,
    tint: Color,
) {
    Icon(
        modifier = modifier,
        painter = painter,
        contentDescription = contentDescription,
        tint = tint,
    )
}
