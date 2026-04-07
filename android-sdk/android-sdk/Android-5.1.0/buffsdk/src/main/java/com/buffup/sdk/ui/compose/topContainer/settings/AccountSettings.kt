package com.buffup.sdk.ui.compose.topContainer.settings

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.RoundedCornersTransformation
import com.buffup.sdk.R
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

@Composable
internal fun AccountSettings(
    authUserAccount: AuthUserAccount?,
    profileIsEnabled: Boolean,
    isBuffPassportUser: Boolean,
    onEditAccountRequest: () -> Unit,
    onSigneOutClicked: () -> Unit
) {
    Row(
        modifier = Modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val accountPhotoRadius = 4.dp
        val accountPhotoRadiusPx = with(LocalDensity.current) { accountPhotoRadius.toPx() }
        Image(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(accountPhotoRadius))
                .conditional(
                    condition = profileIsEnabled,
                    block = {
                        clickable { onEditAccountRequest.invoke() }
                    }
                ),
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(data = authUserAccount?.avatarURL)
                    .apply(block = fun ImageRequest.Builder.() {
                        placeholder(R.drawable.sportbuff_ic_user_avatar)
                        error(R.drawable.sportbuff_ic_user_avatar)
                        transformations(
                            RoundedCornersTransformation(
                                topLeft = accountPhotoRadiusPx,
                                topRight = accountPhotoRadiusPx,
                                bottomLeft = accountPhotoRadiusPx,
                                bottomRight = accountPhotoRadiusPx,
                            )
                        )
                    })
                    .build()
            ),
            contentDescription = authUserAccount?.displayName.orEmpty(),
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(width = 4.dp))
        Text(
            modifier = Modifier
                .clickable {
                    onEditAccountRequest.invoke()
                },
            text = authUserAccount?.displayName.orEmpty(),
            style = BuffTheme.typography.sdk.body.copy(
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
            ),
        )
        Spacer(modifier = Modifier.weight(weight = 1F))
        if (isBuffPassportUser) {
            SignOutButton(onSigneOutClicked = onSigneOutClicked)
        }
    }
}

@Composable
fun SignOutButton(
    onSigneOutClicked: () -> Unit
) {
    Button(
        modifier = Modifier.height(24.dp),
        colors = BuffButtonDefaults.primaryButtonColors(),
        contentPadding = PaddingValues(
            horizontal = 8.dp,
            vertical = 2.dp,
        ),
        onClick = onSigneOutClicked,
    ) {
        Text(
            text = dynamicStringResource(id = R.string.general_logout),
            style = BuffButtonDefaults.primaryButtonTextStyle().copy(
                fontSize = 10.sp,
                lineHeight = 16.sp
            ),
            maxLines = 1,
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountSettingsPreview() {
    ThemeWrapper {
        GradientCard {
            AccountSettings(
                authUserAccount = PreviewUtils.getDummyUser(),
                profileIsEnabled = true,
                isBuffPassportUser = true,
                onEditAccountRequest = {},
                onSigneOutClicked = {}
            )
        }
    }
}
