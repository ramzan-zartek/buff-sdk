package com.buffup.sdk.ui.compose.topContainer.login

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.compose.*
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

@Composable
internal fun SignInBannerFlex(
    modifier: Modifier = Modifier,
    blurBackground: Boolean,
    onSignInClicked: () -> Unit,
    signUpMessage: String?
) {
    val bannerContent = @Composable {
        FlexBanner(
            modifier = modifier,
            onSignInClicked = onSignInClicked,
            signUpMessage = signUpMessage
        )
    }
    if (blurBackground) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(color = Color(0x66000000)),
            contentAlignment = Alignment.TopCenter,
            content = { bannerContent() }
        )
    } else bannerContent()
}

@Composable
private fun FlexBanner(
    modifier: Modifier = Modifier,
    onSignInClicked: () -> Unit,
    signUpMessage: String?
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .border(
                1.dp,
                color = BuffTheme.colors.floatingPanel.transparentBackDrop,
                shape = RoundedCornerShape(4.dp)
            )
            .background(
                color = BuffTheme.colors.floatingPanel.banner.background,
                shape = RoundedCornerShape(4.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = valueOrDynamicStringResource(
                    value = signUpMessage,
                    id = R.string.settings_leaderboardSignupOffer
                ),
                style = BuffTheme.typography.sdk.title.copy(
                    color = BuffTheme.colors.floatingPanel.banner.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                ),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                colors = BuffButtonDefaults.primaryButtonColors(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 6.dp
                ),
                onClick = onSignInClicked,
            ) {
                Text(
                    text = dynamicStringResource(id = R.string.settings_loginOrSignup),
                    style = BuffButtonDefaults.primaryButtonTextStyle().copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun SignInBannerInline(
    modifier: Modifier = Modifier,
    onSignInClicked: () -> Unit,
    signUpMessage: String?
) {
    Box(
        modifier = modifier.background(
            color = BuffTheme.colors.floatingPanel.accent.default.background,
            shape = RectangleShape
        ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier
                    .weight(1F)
                    .padding(start = 14.dp),
                text = valueOrDynamicStringResource(
                    value = signUpMessage,
                    id = R.string.settings_leaderboardSignupOffer
                ),
                style = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.accent.default.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Start
                )
            )
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                colors = BuffButtonDefaults.ctaButtonColors(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 6.dp,
                ),
                onClick = onSignInClicked
            ) {
                Text(
                    text = dynamicStringResource(id = R.string.settings_signUp),
                    style = BuffButtonDefaults.ctaButtonTextStyle().copy(
                        fontSize = 10.sp,
                        letterSpacing = 10.sp.letterSpacingDense(times = 0.02F),
                        lineHeight = 16.sp,
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun SignInBannerPreview() {
    ThemeWrapper {
        SignInBannerFlex(
            modifier = Modifier,
            blurBackground = false,
            onSignInClicked = {},
            signUpMessage = null
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun SignInBannerInlinePreview() {
    ThemeWrapper {
        SignInBannerInline(
            modifier = Modifier,
            onSignInClicked = {},
            signUpMessage = null
        )
    }
}
