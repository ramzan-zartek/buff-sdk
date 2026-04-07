package com.buffup.sdk.ui.compose.buff

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun BoxWithCloseButton(
    modifier: Modifier = Modifier,
    showCloseButton: Boolean,
    onCloseClick: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
    ) {
        content()
        if (showCloseButton) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .width(25.dp)
                    .height(20.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onCloseClick.invoke(true)
                        }
                    )
            )
        }
    }
}