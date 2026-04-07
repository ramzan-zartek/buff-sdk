package com.buffup.sdk.ui.compose.topContainer.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.topContainer.login.AgreementText
import com.buffup.sdk.ui.compose.topContainer.login.SignInBannerFlex
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import org.koin.core.component.KoinComponent

@Composable
internal fun Settings(
    streamId: String,
    component: KoinComponent,
    isSecondScreen: Boolean,
    profileIsEnabled: Boolean,
    editAccount: () -> Unit,
    selectLanguage: () -> Unit,
    onSignInClicked: () -> Unit,
    onSignOutClicked: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit
) {
    val authViewModel = remember {
        component.getStreamScoped<AuthViewModel>(streamId)
    }
    val accountViewModel = remember {
        component.getStreamScoped<AccountViewModel>(streamId)
    }
    val settingsViewModel = remember {
        component.getStreamScoped<SettingsViewModel>(streamId)
    }
    val streamViewModel = remember {
        component.getStreamScoped<StreamViewModel>(streamId)
    }
    DisposableEffect(Unit) {
        onDispose {
            accountViewModel.release()
        }
    }
    SettingsInternal(
        authViewModel = authViewModel,
        accountViewModel = accountViewModel,
        settingsViewModel = settingsViewModel,
        streamViewModel = streamViewModel,
        isSecondScreen = isSecondScreen,
        profileIsEnabled = profileIsEnabled,
        editAccount = editAccount,
        selectLanguage = selectLanguage,
        onSignInClicked = onSignInClicked,
        onSignOutClicked = onSignOutClicked,
        onNavigateToTerms = onNavigateToTerms,
        onNavigateToPrivacy = onNavigateToPrivacy
    )
}

@Composable
private fun SettingsInternal(
    authViewModel: AuthViewModel,
    accountViewModel: AccountViewModel,
    settingsViewModel: SettingsViewModel,
    streamViewModel: StreamViewModel,
    isSecondScreen: Boolean,
    profileIsEnabled: Boolean,
    editAccount: () -> Unit,
    selectLanguage: () -> Unit,
    onSignInClicked: () -> Unit,
    onSignOutClicked: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
) {
    LaunchedEffect(accountViewModel) {
        accountViewModel.requestAccount(force = true)
    }
    val signInBannerVisible by authViewModel.signInBannerVisible
    val authUserAccount by accountViewModel.authUserAccount.collectAsState(initial = null)
    val signUpConfig by streamViewModel.signUpConfig.observeAsState()
    val signUpMessages = signUpConfig?.signUpMessages
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (signInBannerVisible) {
                SignInBannerFlex(
                    modifier = Modifier.fillMaxWidth(),
                    blurBackground = false,
                    onSignInClicked = onSignInClicked,
                    signUpMessage = signUpMessages?.get()?.settingsTab
                )
            } else {
                AccountSettings(
                    authUserAccount = authUserAccount,
                    profileIsEnabled = profileIsEnabled,
                    isBuffPassportUser = authViewModel.isBuffPassportUser.value,
                    onEditAccountRequest = editAccount,
                    onSigneOutClicked = onSignOutClicked
                )
            }
            BuffSettings(
                settingsViewModel = settingsViewModel,
                itemHeight = if (signInBannerVisible) 28.dp else 40.dp,
                isSecondScreen = isSecondScreen,
                onLanguageSelectRequest = selectLanguage
            )
            if (!signInBannerVisible) {
                Spacer(
                    modifier = Modifier
                        .height(0.dp)
                        .weight(1F)
                )
                AgreementText(
                    modifier = Modifier
                        .fillMaxWidth(fraction = 0.7F)
                        .align(Alignment.CenterHorizontally),
                    longText = false,
                    onNavigateToTerms = onNavigateToTerms,
                    onNavigateToPrivacy = onNavigateToPrivacy,
                )
            }
        }
    }
}
