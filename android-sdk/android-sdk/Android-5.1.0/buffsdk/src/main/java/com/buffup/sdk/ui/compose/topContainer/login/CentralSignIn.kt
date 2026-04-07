package com.buffup.sdk.ui.compose.topContainer.login

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults

@Composable
internal fun CentralSignIn(
    onBackPressed: () -> Unit,
    onLogin: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit
) {
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Content(
            onBackPressed = onBackPressed,
            onLogin = onLogin,
            onNavigateToTerms = onNavigateToTerms,
            onNavigateToPrivacy = onNavigateToPrivacy
        )
    }
}

@Composable
private fun Content(
    onBackPressed: () -> Unit,
    onLogin: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AlignedTitleTopBar(
            title = dynamicStringResource(id = R.string.settings_loginOrSignup),
            titleTextAlign = TextAlign.Center,
            onBackPressed = onBackPressed,
        )
        Spacer(
            modifier = Modifier
                .height(ButtonDefaults.MinHeight + 16.dp)
        )
        Button(
            modifier = Modifier
                .fillMaxWidth(fraction = 0.7F),
            colors = BuffButtonDefaults.primaryButtonColors(),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 8.dp,
            ),
            onClick = {
                onLogin.invoke()
            },
        ) {
            Text(
                text = dynamicStringResource(id = R.string.auth_continueWithEmail),
                style = BuffButtonDefaults.primaryButtonTextStyle().copy(
                    fontSize = 12.sp,
                    lineHeight = 14.4.sp
                ),
                maxLines = 1,
            )
        }
        Spacer(
            modifier = Modifier
                .height(0.dp)
                .weight(1F)
        )
        AgreementText(
            modifier = Modifier.fillMaxWidth(fraction = 0.7F),
            onNavigateToTerms = onNavigateToTerms,
            onNavigateToPrivacy = onNavigateToPrivacy,
        )
    }
}
