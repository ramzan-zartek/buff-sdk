package com.buffup.sdk.ui.compose.topContainer.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.static.StaticResourcesViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

@Composable
internal fun InlineHtmlTextContainer(
    component: KoinComponent,
    title: String?,
    sourceURL: String,
    onBackPressed: () -> Unit,
) {
    val viewModel = remember { component.get<StaticResourcesViewModel>() }
    LaunchedEffect(key1 = sourceURL) {
        viewModel.loadContent(sourceURL = sourceURL)
    }
    val htmlContent by viewModel.getResource(sourceURL).observeAsState(initial = null)
    InlineHtmlTextContainer(
        title = title,
        htmlContent = htmlContent,
        onBackPressed = onBackPressed,
    )
}

@Composable
internal fun InlineHtmlTextContainer(
    title: String?,
    htmlContent: String?,
    onBackPressed: () -> Unit,
) {
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!title.isNullOrBlank()) {
                AlignedTitleTopBar(
                    title = title,
                    titleTextAlign = TextAlign.Center,
                    onBackPressed = onBackPressed,
                )
                Spacer(modifier = Modifier.height(height = 8.dp))
            }
            HtmlText(
                modifier = Modifier
                    .padding(all = 16.dp)
                    .verticalScroll(rememberScrollState()),
                text = htmlContent.orEmpty(),
                color = BuffTheme.colors.floatingPanel.default.text,
                fontFamily = BuffTheme.typography.sdk.fontFamily,
                fontSize = 12.sp,
                letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 16.sp,
            )
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InlineHtmlTextContentPreview() {
    ThemeWrapper {
        InlineHtmlTextContainer(
            title = "Template",
            htmlContent = "<body>\n" +
                    "\n" +
                    "<h1>Hello World</h1>\n" +
                    "\n" +
                    "<p>With love from compose</p>\n" +
                    "\n" +
                    "</body>",
            onBackPressed = {},
        )
    }
}
