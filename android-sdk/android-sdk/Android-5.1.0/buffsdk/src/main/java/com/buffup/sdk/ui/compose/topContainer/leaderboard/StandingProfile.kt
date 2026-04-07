package com.buffup.sdk.ui.compose.topContainer.leaderboard

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.component.ActionButtonVariant
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.rankWithSuffix
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

@Composable
internal fun StandingProfile(
    settingsViewModel: SettingsViewModel,
    source: String,
    boardType: String,
    user: StandingUser,
    onBackPressed: () -> Unit,
    isEditActionsEnabled: Boolean = false,
    kickUser: ((user: StandingUser) -> Unit)? = null
) {
    val language by settingsViewModel.languagePreference.observeAsState(initial = Constants.Language.Fallback)
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AlignedTitleTopBar(
                modifier = Modifier.background(BuffTheme.colors.floatingPanel.profile),
                title = source,
                titleTextAlign = TextAlign.Start,
                onBackPressed = onBackPressed,
            )
            StandingProfile(
                language = language,
                boardType = boardType,
                avatarURL = user.avatarURL,
                displayName = user.displayName,
                score = user.points,
                rank = user.rank,
                isEditActionsEnabled = isEditActionsEnabled,
                kickUser = {
                    kickUser?.invoke(user)
                }
            )
        }
    }
}

@Composable
private fun StandingProfile(
    language: Language,
    boardType: String,
    avatarURL: String?,
    displayName: String,
    score: Int?,
    rank: Int?,
    isEditActionsEnabled: Boolean = false,
    kickUser: (() -> Unit)? = null
) {
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BannerWithAvatar(url = avatarURL)
        Spacer(modifier = Modifier.height(height = 4.dp))
        Text(
            text = displayName,
            style = BuffTheme.typography.sdk.heading.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 24.sp,
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.height(height = 4.dp))
        Standings(
            language = language,
            boardType = boardType,
            rank = rank,
            score = score,
        )
        if (isEditActionsEnabled) {
            Spacer(modifier = Modifier.height(14.dp))
            ActionButtonVariant(
                text = dynamicStringResource(R.string.friends_removeFromGroup),
                modifier = Modifier.wrapContentWidth(),
                colors = BuffButtonDefaults.dangerButtonColors(),
                textStyle = BuffButtonDefaults.dangerButtonTextStyle().copy(
                    fontSize = 12.sp,
                    letterSpacing = TextUnit.Unspecified,
                    lineHeight = 16.sp
                )
            ) {
                kickUser?.invoke()
            }
        }
        Spacer(modifier = Modifier.weight(weight = 1F))
    }
}

@Composable
internal fun BannerWithAvatar(url: String?) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val imageSize = 88.dp
        val imagePaddingTop = 14.dp
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = (imageSize / 2) + imagePaddingTop)
                .background(BuffTheme.colors.floatingPanel.default.background.solid())
                .align(Alignment.TopCenter),
        )
        val accountImageShape = CircleShape
        Image(
            modifier = Modifier
                .padding(top = imagePaddingTop)
                .size(imageSize)
                .clip(accountImageShape)
                .background(
                    color = BuffTheme.colors.floatingPanel.profile,
                    shape = accountImageShape,
                )
                .border(
                    width = 4.dp,
                    color = BuffTheme.colors.floatingPanel.icon,
                    shape = accountImageShape,
                )
                .align(Alignment.Center),
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(data = url)
                    .apply(block = fun ImageRequest.Builder.() {
                        placeholder(R.drawable.sportbuff_ic_user_avatar)
                        error(R.drawable.sportbuff_ic_user_avatar)
                        transformations(CircleCropTransformation())
                    })
                    .build()
            ),
            contentDescription = "Profile Avatar",
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun Standings(
    language: Language,
    boardType: String,
    rank: Int?,
    score: Int?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(fraction = 1F),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (rank != null) {
            Spacer(modifier = Modifier.width(width = 5.dp))
            Score(
                prefix = boardType,
                suffix = rank.rankWithSuffix(language = language),
            )
            Spacer(modifier = Modifier.width(width = 5.dp))
        }
        if (score != null) {
            Spacer(modifier = Modifier.width(width = 5.dp))
            Score(
                prefix = dynamicStringResource(id = R.string.general_points),
                suffix = score.toString(),
            )
            Spacer(modifier = Modifier.width(width = 5.dp))
        }
    }
}

@Composable
internal fun Score(
    prefix: String,
    suffix: String,
) {
    val scoreText = dynamicStringResource(id = R.string.friends_scoreStats, prefix, suffix)
    val suffixStartIndex = scoreText.indexOf(suffix, startIndex = prefix.length)
    val suffixEndIndex = suffixStartIndex + suffix.length
    Text(
        text = buildAnnotatedString {
            append(scoreText)
            // score suffix
            addStyle(
                style = SpanStyle(fontWeight = FontWeight.Normal),
                start = suffixStartIndex,
                end = suffixEndIndex,
            )
        },
        style = BuffTheme.typography.sdk.heading.copy(
            color = BuffTheme.colors.floatingPanel.default.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 14.4.sp,
            textAlign = TextAlign.Center,
        ),
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StandingProfilePreview() {
    ThemeWrapper {
        GradientCard {
            StandingProfile(
                language = Constants.Language.Fallback,
                boardType = "Coca Cola",
                avatarURL = "",
                displayName = "",
                score = 4,
                rank = 200,
            )
        }
    }
}
