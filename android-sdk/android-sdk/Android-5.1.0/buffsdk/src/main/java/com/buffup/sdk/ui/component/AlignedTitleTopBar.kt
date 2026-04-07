package com.buffup.sdk.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun AlignedTitleTopBar(
    modifier: Modifier = Modifier,
    title: String,
    titleTextAlign: TextAlign,
    showBackArrow: Boolean = true,
    titleTextModifier: Modifier? = null,
    onBackPressed: (() -> Unit)? = null,
    topBarActionItem: (@Composable RowScope.() -> Unit)? = null,
) {
    val imageSize = 24.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 30.dp)
            .padding(start = 8.dp, top = 6.dp, end = 8.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBackArrow) {
            Box(
                modifier = Modifier
                    .size(imageSize)
                    .clickable { onBackPressed?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                        .rotate(integerResource(R.integer.viewRotationYRTL).toFloat()),
                    painter = painterResource(id = R.drawable.sportbuff_ic_arrow_back),
                    contentDescription = dynamicStringResource(id = R.string.general_back),
                    colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.default.text),
                )
            }
        }
        val textModifier: Modifier = when {
            titleTextModifier != null -> titleTextModifier
            titleTextAlign == TextAlign.Center -> Modifier
                .weight(weight = 1F)
                .padding(horizontal = 2.dp)
            else -> Modifier.padding(horizontal = 8.dp)
        }
        Text(
            modifier = textModifier,
            text = title,
            style = BuffTheme.typography.sdk.title.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
                textAlign = titleTextAlign,
            ),
        )
        if (topBarActionItem != null) {
            if (titleTextAlign != TextAlign.Center) {
                Spacer(modifier = Modifier.weight(weight = 1F))
            }
            topBarActionItem.invoke(this)
        } else if (showBackArrow) {
            Spacer(modifier = Modifier.width(imageSize))
        }
    }
}

@Preview
@Composable
fun AlignedTitleTopBarPreview() {
    ThemeWrapper {
        GradientCard {
            Column {
                AlignedTitleTopBar(
                    title = "Start Aligned Title",
                    titleTextAlign = TextAlign.Start,
                    onBackPressed = {},
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(color = Color.White))
                AlignedTitleTopBar(
                    title = "Center Aligned Title",
                    titleTextAlign = TextAlign.Center,
                    onBackPressed = {},
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(color = Color.White))
                AlignedTitleTopBar(
                    title = "Center Aligned Title",
                    titleTextAlign = TextAlign.Center,
                    showBackArrow = false
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
