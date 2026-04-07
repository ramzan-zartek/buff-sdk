package com.buffup.sdk.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
@Deprecated(
    message = "Use AlignedTitleTopBar instead",
    ReplaceWith("AlignedTitleTopBar"),
)
internal fun TopBar(
    title: String,
    backAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                backAction.invoke()
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.sportbuff_ic_back_arrow),
            contentDescription = dynamicStringResource(id = R.string.general_back),
            colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon),
            modifier = Modifier.rotate(integerResource(R.integer.viewRotationYRTL).toFloat())
        )
        Text(
            text = title,
            style = BuffTheme.typography.sdk.heading,
            color = BuffTheme.colors.floatingPanel.default.text,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Preview
@Composable
fun ToolbarPreview() {
    TopBar("title", {})
}
