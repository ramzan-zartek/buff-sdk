package com.buffup.sdk.ui.compose.topContainer.settings

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.common.getDisplayName
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.theme.BuffTheme

@Composable
internal fun BuffSettings(
    settingsViewModel: SettingsViewModel,
    itemHeight: Dp,
    isSecondScreen: Boolean,
    onLanguageSelectRequest: () -> Unit,
) {
    val buffSettings = settingsViewModel.settingsConfig.observeAsState()
    val settingsConfig = buffSettings.value
    val languageSettings = settingsViewModel.languagePreference.observeAsState()
    val languageState = languageSettings.value ?: Constants.Language.Fallback
    val settingItemModifier = Modifier
        .height(itemHeight)
        .padding(horizontal = 8.dp)

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!isSecondScreen) {
            SnoozeBuffsSetting(
                modifier = settingItemModifier,
                isSnoozeEnabled = settingsConfig?.userSettings?.isSnoozed == true,
                onSnoozeSettingChanged = {
                    settingsViewModel.snoozeBuffs()
                },
            )
        }
        if (settingsConfig?.showSoundToggle == true) {
            SoundSetting(
                modifier = settingItemModifier,
                isSoundMuted = settingsConfig.userSettings.isMuted,
                onSoundSettingChanged = {
                    settingsViewModel.updateSettings(isMuted = it)
                },
            )
        }
        ReactionsSetting(
            modifier = settingItemModifier,
            isReactionsEnabled = settingsConfig?.userSettings?.isReactionsEnabled == true,
            onReactionsItemClicked = {
                settingsViewModel.setReactionsEnabled(enabled = it)
            }
        )
        LanguageSetting(
            modifier = settingItemModifier,
            language = languageState,
            onLanguageItemClicked = {
                onLanguageSelectRequest()
            },
        )
    }
}

@Composable
private fun SnoozeBuffsSetting(
    modifier: Modifier = Modifier,
    isSnoozeEnabled: Boolean,
    onSnoozeSettingChanged: (isSnoozeEnabled: Boolean) -> Unit,
) {
    val label = dynamicStringResource(id = R.string.settings_snooze)
    SettingItem(
        modifier = modifier,
        label = label,
        iconImageDescription = label,
        iconImageRes = R.drawable.sportbuff_ic_snooze_filled,
        actionContent = {
            ItemActionCheckable(
                isChecked = isSnoozeEnabled,
                onCheckChangedAction = { isChecked -> onSnoozeSettingChanged(isChecked) }
            )
        },
    )
}

@Composable
private fun SoundSetting(
    modifier: Modifier = Modifier,
    isSoundMuted: Boolean,
    onSoundSettingChanged: (isMuted: Boolean) -> Unit,
) {
    val label = dynamicStringResource(id = R.string.settings_sound)

    SettingItem(
        modifier = modifier,
        label = label,
        iconImageDescription = label,
        iconImageRes = if (isSoundMuted) R.drawable.sportbuff_ic_sound_off
        else R.drawable.sportbuff_ic_sound_on,
        actionContent = {
            ItemActionCheckable(
                isChecked = !isSoundMuted,
                onCheckChangedAction = { isChecked -> onSoundSettingChanged(!isChecked) }
            )
        },
    )
}

@Composable
private fun ReactionsSetting(
    modifier: Modifier = Modifier,
    isReactionsEnabled: Boolean,
    onReactionsItemClicked: (isEnabled: Boolean) -> Unit,
) {
    val label = dynamicStringResource(id = R.string.settings_reactions)
    SettingItem(
        modifier = modifier,
        label = label,
        iconImageDescription = label,
        iconImageRes = R.drawable.sportbuff_ic_settings_reactions,
        imageSize = 48.dp,
        actionContent = {
            ItemActionCheckable(
                isChecked = isReactionsEnabled,
                onCheckChangedAction = { isChecked -> onReactionsItemClicked(isChecked) }
            )
        },
    )
}

@Composable
private fun LanguageSetting(
    modifier: Modifier = Modifier,
    language: Language,
    onLanguageItemClicked: () -> Unit,
) {
    SettingItem(
        modifier = modifier.clickable {
            onLanguageItemClicked.invoke()
        },
        label = language.getDisplayName(),
        iconImageDescription = language.getDisplayName(),
        iconImageRes = R.drawable.sportbuff_ic_language,
        actionContent = {
            ItemActionImage(
                modifier = Modifier.size(10.dp),
                iconImageRes = R.drawable.sportbuff_ic_arrow_forward,
                iconImageDescription = dynamicStringResource(id = R.string.settings_language),
            )
            Spacer(modifier = Modifier.width(8.dp))
        },
    )
}

@Composable
private fun SettingItem(
    modifier: Modifier = Modifier,
    label: String,
    iconImageDescription: String,
    @DrawableRes iconImageRes: Int,
    imageSize: Dp = 12.dp,
    actionContent: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = BuffTheme.colors.floatingPanel.inverse.copy(
                        alpha = 0.05F,
                    ),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.size(imageSize),
                painter = painterResource(iconImageRes),
                contentDescription = iconImageDescription,
                colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label.trim(),
            color = BuffTheme.colors.floatingPanel.default.text,
            style = BuffTheme.typography.sdk.body.copy(
                fontSize = 12.sp,
                lineHeight = 14.4.sp,
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.weight(weight = 1F))
        actionContent.invoke(this)
    }
}

@Composable
private fun ItemActionCheckable(
    isChecked: Boolean,
    onCheckChangedAction: (checked: Boolean) -> Unit,
) {
    Switch(
        checked = isChecked,
        onCheckedChange = onCheckChangedAction,
        colors = SwitchDefaults.colors(
            checkedThumbColor = BuffTheme.colors.shades.white,
            checkedTrackColor = BuffTheme.colors.floatingPanel.accent.default.background,
            checkedTrackAlpha = 1F,
            uncheckedThumbColor = BuffTheme.colors.shades.white,
            uncheckedTrackColor = BuffTheme.colors.floatingPanel.toggleSwitch,
            uncheckedTrackAlpha = 1F,
        )
    )
}

@Composable
private fun ItemActionImage(
    modifier: Modifier,
    @DrawableRes iconImageRes: Int,
    iconImageDescription: String,
) {
    Image(
        modifier = modifier,
        painter = painterResource(iconImageRes),
        contentDescription = iconImageDescription,
        colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon),
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BuffSettingsPreview() {
    val settingItemModifier = Modifier
        .height(28.dp)
        .padding(horizontal = 8.dp)

    ThemeWrapper {
        GradientCard {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SnoozeBuffsSetting(
                    modifier = settingItemModifier,
                    isSnoozeEnabled = false,
                    onSnoozeSettingChanged = {},
                )
                SoundSetting(
                    modifier = settingItemModifier,
                    isSoundMuted = false,
                    onSoundSettingChanged = {},
                )
                ReactionsSetting(
                    modifier = settingItemModifier,
                    isReactionsEnabled = true,
                    onReactionsItemClicked = {}
                )
                LanguageSetting(
                    modifier = settingItemModifier,
                    language = Constants.Language.Fallback,
                    onLanguageItemClicked = {},
                )
            }
        }
    }
}
