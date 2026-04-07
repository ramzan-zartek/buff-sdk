package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalAbsoluteElevation
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient

@Composable
internal fun GradientCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(dimensionResource(id = R.dimen.default_corner_radius_small)),
    elevation: Dp = dimensionResource(id = R.dimen.material_card_elevation_default),
    backgroundGradient: Gradient = BuffTheme.colors.floatingPanel.default.background,
    content: @Composable () -> Unit,
) {
    val contentColor = contentColorFor(BuffTheme.colors.floatingPanel.default.background.solid())
    val absoluteElevation = LocalAbsoluteElevation.current + elevation
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        LocalAbsoluteElevation provides absoluteElevation
    ) {
        Box(
            modifier
                .alpha(alpha = 1F)
                .background(
                    color = Color.Transparent,
                    shape = shape,
                )
                .gradientBackground(
                    gradient = backgroundGradient,
                    shape = shape,
                    alpha = 1F,
                )
                .clip(shape)
                .then(Modifier
                    .semantics(mergeDescendants = false) {}
                    .pointerInput(Unit) { }
                ),
            propagateMinConstraints = true,
            content = { content() },
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GradientCardPreview() {
    ThemeWrapper {
        Box(
            modifier = Modifier.background(Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Gradient Background",
                color = BuffTheme.colors.floatingPanel.default.text,
            )
            GradientCard(
                modifier = Modifier.padding(all = 20.dp),
            ) {
                Box(
                    modifier = Modifier.size(width = 300.dp, height = 180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Gradient Card",
                        color = BuffTheme.colors.floatingPanel.default.text,
                    )
                }
            }
        }
    }
}
