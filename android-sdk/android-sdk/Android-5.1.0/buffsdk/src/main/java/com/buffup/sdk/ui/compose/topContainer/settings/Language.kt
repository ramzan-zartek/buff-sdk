package com.buffup.sdk.ui.compose.topContainer.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.common.getDisplayName
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import org.koin.core.component.KoinComponent

@Composable
internal fun Languages(
    streamId: String,
    component: KoinComponent,
    languageSelected: () -> Unit,
) {
    val settingsViewModel = remember { component.getStreamScoped<SettingsViewModel>(streamId) }
    Languages(settingsViewModel, languageSelected)
}

@Composable
internal fun Languages(
    settingsViewModel: SettingsViewModel,
    languageSelected: () -> Unit,
) {
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AlignedTitleTopBar(
                title = dynamicStringResource(id = R.string.settings_language),
                titleTextAlign = TextAlign.Center,
                onBackPressed = languageSelected,
            )
            LanguagesList(settingsViewModel)
        }
    }
}

@Composable
internal fun LanguagesList(
    settingsViewModel: SettingsViewModel,
) {
    val languages = settingsViewModel.languages.observeAsState()
    val selectedLanguage = settingsViewModel.languagePreference.observeAsState()

    languages.value?.let { list ->
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            list.iterator().forEach {
                val isSelected = it == selectedLanguage.value
                LanguageItem(it, isSelected) { item ->
                    settingsViewModel.updateSettings(language = item)
                }
            }
        }
    }
}

@Composable
internal fun LanguageItem(
    language: Language,
    isSelected: Boolean,
    onLanguageSelected: (language: Language) -> Unit,
) {
    val languageTitle = language.getDisplayName()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp)
            .clickable {
                onLanguageSelected.invoke(language)
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .height(IntrinsicSize.Max),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(id = R.drawable.sportbuff_ic_check_bg_star),
                    contentDescription = languageTitle,
                    colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.accent.default.background),
                )
                Image(
                    painter = painterResource(id = R.drawable.sportbuff_ic_check_mark_star),
                    contentDescription = languageTitle,
                    colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.accent.default.text),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .border(
                        width = 1.dp,
                        color = BuffTheme.colors.floatingPanel.inverse,
                        shape = CircleShape,
                    )
                    .background(
                        color = BuffTheme.colors.floatingPanel.inverse,
                        shape = CircleShape,
                    )
                    .clip(shape = CircleShape),
            )
        }

        Row(
            modifier = Modifier
                .weight(1F)
                .padding(start = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = languageTitle,
                style = BuffTheme.typography.sdk.body.copy(
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    letterSpacing = 16.sp.letterSpacingDense(times = 0.02F),
                    lineHeight = 19.2.sp,
                ),
                color = BuffTheme.colors.floatingPanel.default.text,
            )
        }
    }
}
