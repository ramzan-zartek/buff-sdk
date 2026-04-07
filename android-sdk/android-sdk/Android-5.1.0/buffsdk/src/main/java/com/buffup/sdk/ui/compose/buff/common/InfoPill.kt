package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.isNotEmpty
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient

@Composable
internal fun InfoPill(
    modifier: Modifier = Modifier,
    badge: Badge,
    backgroundColor: Gradient = BuffTheme.colors.infoPill.default.background
) {
    Row(
        modifier = modifier
            .heightIn(min = 20.dp)
            .gradientBackground(
                gradient = backgroundColor,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (badge.prefix != null && badge.prefix.isNotEmpty) {
            Text(
                text = badge.prefix.text,
                modifier = Modifier.wrapContentSize(),
                style = BuffTheme.typography.buff.caption.copy(
                    color = badge.prefix.color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.width(2.dp))
        }
        if (badge.suffix != null && badge.suffix.isNotEmpty) {
            Text(
                text = badge.suffix.text,
                modifier = Modifier.wrapContentSize(),
                style = BuffTheme.typography.buff.caption.copy(
                    color = badge.suffix.color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BadgeChipPreview() {
    ThemeWrapper {
        InfoPill(
            badge = Badge(
                ColoredText(
                    text = "+15pts",
                    color = BuffTheme.colors.infoPill.default.text,
                ),
                ColoredText(
                    text = "Thanks for voting",
                    color = BuffTheme.colors.infoPill.default.text,
                ),
            )
        )
    }
}
