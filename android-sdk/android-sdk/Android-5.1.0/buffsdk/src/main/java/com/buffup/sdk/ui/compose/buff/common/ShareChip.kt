package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun ShareChip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = 20.dp)
            .background(Color(0xFF1977D4), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = com.buffup.sdk.R.drawable.sportbuff_ic_share),
            modifier = Modifier
                .width(9.dp)
                .height(8.dp),
            contentDescription = "share",
            tint = BuffTheme.colors.shades.white
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = dynamicStringResource(id = com.buffup.sdk.R.string.socialShare_share),
            modifier = Modifier.wrapContentSize(),
            style = BuffTheme.typography.buff.caption.copy(
                color = BuffTheme.colors.shades.white,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BadgeChipPreview() {
    ThemeWrapper {
        ShareChip()
    }
}
