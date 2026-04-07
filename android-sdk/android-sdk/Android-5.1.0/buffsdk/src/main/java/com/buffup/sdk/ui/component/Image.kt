package com.buffup.sdk.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun ImageWithBackground(
    modifier: Modifier = Modifier,
    backgroundColor: Color = BuffTheme.colors.floatingPanel.inverse,
    backgroundShape: Shape = RoundedCornerShape(4.dp),
    image: Painter,
    contentDescription: String,
    imageTint: ColorFilter = ColorFilter.tint(BuffTheme.colors.navBar.default.text),
    showDot: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .background(backgroundColor, backgroundShape)
            .clickable {
                onClick.invoke()
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Image(
            painter = image,
            contentDescription = contentDescription,
            colorFilter = imageTint,
            modifier = Modifier
                .padding(4.dp)
                .align(Alignment.Center)
        )
        if (showDot) {
            Box(
                modifier = Modifier
                    .wrapContentSize()
                    .align(Alignment.TopEnd)
                    .padding(2.5.dp)
            ) {
                Box(
                    modifier = Modifier.size(8.dp)
                        .background(Color(0xFFFF0000), shape = CircleShape)
                )
            }
        }
    }
}
