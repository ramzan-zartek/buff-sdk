package com.buffup.sdk.ui.compose.topContainer.common

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun TextMessageNeutral(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    spaceBetween: Dp = 5.dp,
    @DrawableRes imageResId: Int? = null,
    imageContentDescription: String? = null,
    color: Color = BuffTheme.colors.floatingPanel.accent.default.background,
    message: String,
    messageTextStyle: TextStyle = BuffTheme.typography.sdk.caption.copy(
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 12.sp,
    ),
) {
    Row(
        modifier = modifier.then(Modifier.padding(horizontal = 4.dp)),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment,
    ) {
        if (imageResId != null) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = imageContentDescription.orEmpty(),
                colorFilter = ColorFilter.tint(color),
            )
            Spacer(modifier = Modifier.width(spaceBetween))
        }
        Text(
            text = message,
            color = color,
            maxLines = 1,
            style = messageTextStyle,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun TextMessageError(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    spaceBetween: Dp = 5.dp,
    @DrawableRes imageResId: Int? = null,
    imageContentDescription: String? = null,
    color: Color = BuffTheme.colors.floatingPanel.semantic.error,
    message: String,
    messageTextStyle: TextStyle = BuffTheme.typography.sdk.caption.copy(
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 12.sp,
    ),
) {
    Row(
        modifier = modifier.then(Modifier.padding(horizontal = 4.dp)),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment,
    ) {
        if (imageResId != null) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = imageContentDescription.orEmpty(),
                colorFilter = ColorFilter.tint(color),
            )
            Spacer(modifier = Modifier.width(spaceBetween))
        }
        Text(
            text = message,
            color = color,
            maxLines = 1,
            style = messageTextStyle,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TextMessagePreview() {
    ThemeWrapper {
        GradientCard {
            Column(
                modifier = Modifier.width(300.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TextMessageNeutral(
                    message = "This is a neutral message",
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextMessageError(
                    message = "This is a warning message",
                    imageResId = R.drawable.sportbuff_ic_info,
                    imageContentDescription = dynamicStringResource(id = R.string.general_info),
                )
            }
        }
    }
}
