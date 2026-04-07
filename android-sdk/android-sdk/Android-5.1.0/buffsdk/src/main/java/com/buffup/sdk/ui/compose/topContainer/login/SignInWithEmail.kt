package com.buffup.sdk.ui.compose.topContainer.login

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.common.extensions.isEmailAddressValid
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.component.SimpleTextField
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import org.koin.core.component.KoinComponent

@Composable
internal fun SignInWithEmail(
    component: KoinComponent,
    streamId: String,
    onBackPressed: () -> Unit,
    onPasscodeRequestSuccessful: (String) -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit
) {
    val authViewModel = remember { component.getStreamScoped<AuthViewModel>(streamId) }
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Content(
            authViewModel = authViewModel,
            onBackPressed = onBackPressed,
            onPasscodeRequestSuccessful = onPasscodeRequestSuccessful,
            onNavigateToTerms = onNavigateToTerms,
            onNavigateToPrivacy = onNavigateToPrivacy
        )
    }
}

@Composable
private fun Content(
    authViewModel: AuthViewModel,
    onBackPressed: () -> Unit,
    onPasscodeRequestSuccessful: (String) -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit
) {
    var emailError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AlignedTitleTopBar(
            title = dynamicStringResource(id = R.string.auth_continueWithEmail),
            titleTextAlign = TextAlign.Center,
            onBackPressed = onBackPressed,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(fraction = 0.7F)
                .weight(1F),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            LoginForm(
                loading,
                emailError,
                onLoginRequest = { email ->
                    loading = true
                    authViewModel.signInUsingEmail(
                        email = email,
                        onSuccess = {
                            loading = false
                            onPasscodeRequestSuccessful(email)
                        },
                        onError = {
                            loading = false
                            emailError = true
                        },
                    )
                },
                onEmailError = {
                    emailError = it
                }
            )
        }
        AgreementText(
            modifier = Modifier.fillMaxWidth(fraction = 0.7F),
            onNavigateToTerms = onNavigateToTerms,
            onNavigateToPrivacy = onNavigateToPrivacy,
        )
    }
}

@Composable
private fun LoginForm(
    loading: Boolean,
    emailError: Boolean,
    onLoginRequest: (email: String) -> Unit,
    onEmailError: (error: Boolean) -> Unit
) {
    var emailAddress by remember { mutableStateOf("") }
    Spacer(modifier = Modifier.height(8.dp))
    SimpleTextField(
        value = emailAddress,
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.MinHeight),
        borderColor = BuffTheme.colors.floatingPanel.border,
        backGroundColor = BuffTheme.colors.shades.white,
        onChange = { value ->
            emailAddress = value.trim()
            onEmailError.invoke(false)
        },
        readOnly = loading,
        decorationBox = { innerTextField ->
            Box(Modifier.padding(8.dp)) {
                if (emailAddress.isBlank()) {
                    Text(
                        text = dynamicStringResource(id = R.string.general_emailAddress),
                        style = BuffTheme.typography.sdk.caption.copy(
                            color = BuffTheme.colors.floatingPanel.default.text,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                            lineHeight = 16.sp,
                        ),
                    )
                }
                innerTextField()
            }
        },
        colorBrush = SolidColor(BuffTheme.colors.shades.black),
        singleLine = true,
        textStyle = BuffTheme.typography.sdk.body.copy(
            color = BuffTheme.colors.shades.black,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
            lineHeight = 16.sp,
            textAlign = TextAlign.Start,
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
        ),
    )
    if (emailError) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.drawable.sportbuff_ic_info),
                contentDescription = dynamicStringResource(id = R.string.general_info),
                colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.semantic.error),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = dynamicStringResource(id = R.string.error_validEmail),
                style = BuffTheme.typography.sdk.caption.copy(
                    color = BuffTheme.colors.floatingPanel.semantic.error,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                ),
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        modifier = Modifier.fillMaxWidth(),
        colors = BuffButtonDefaults.primaryButtonColors(),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 8.dp,
        ),
        enabled = !loading,
        onClick = {
            if (emailAddress.isEmailAddressValid()) {
                onEmailError.invoke(false)
                onLoginRequest(emailAddress)
            } else {
                onEmailError.invoke(true)
            }
        },
    ) {
        Text(
            text = if (loading) dynamicStringResource(id = R.string.auth_sendingPasscode)
            else dynamicStringResource(id = R.string.general_continue),
            style = BuffButtonDefaults.primaryButtonTextStyle().copy(
                color = BuffTheme.colors.button.primary.text.copy(
                    alpha = if (!loading) {
                        1F
                    } else {
                        0.5F
                    }
                ),
                fontSize = 12.sp,
                lineHeight = 14.4.sp
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun AgreementText(
    modifier: Modifier = Modifier,
    longText: Boolean = true,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
) {
    val termsOfService = dynamicStringResource(id = R.string.general_termsOfService)
    val privacyPolicy = dynamicStringResource(id = R.string.general_privacyPolicy)
    val signUpTermsAndConditions = if (longText) {
        dynamicStringResource(id = R.string.auth_termsAndPolicy)
    } else {
        dynamicStringResource(id = R.string.settings_terms_and_policy, termsOfService, privacyPolicy)
    }

    val termsOfServiceStartIndex = signUpTermsAndConditions.indexOf(termsOfService)
    val termsOfServiceEndIndex = termsOfServiceStartIndex + termsOfService.length
    val privacyPolicyStartIndex = signUpTermsAndConditions.indexOf(privacyPolicy)
    val privacyPolicyEndIndex = privacyPolicyStartIndex + privacyPolicy.length

    val clickableTextSpanTag = "type"
    val annotatedTermsString = buildAnnotatedString {
        append(signUpTermsAndConditions)
        // terms of service
        addStyle(
            style = SpanStyle(
                color = BuffTheme.colors.floatingPanel.linkButton,
                textDecoration = TextDecoration.Underline,
            ),
            start = termsOfServiceStartIndex,
            end = termsOfServiceEndIndex,
        )
        addStringAnnotation(
            tag = clickableTextSpanTag,
            annotation = "terms",
            start = termsOfServiceStartIndex,
            end = termsOfServiceEndIndex,
        )
        // privacy policy
        addStyle(
            style = SpanStyle(
                color = BuffTheme.colors.floatingPanel.linkButton,
                textDecoration = TextDecoration.Underline,
            ),
            start = privacyPolicyStartIndex,
            end = privacyPolicyEndIndex,
        )
        addStringAnnotation(
            tag = clickableTextSpanTag,
            annotation = "privacy",
            start = privacyPolicyStartIndex,
            end = privacyPolicyEndIndex,
        )
    }
    ClickableText(
        modifier = modifier.padding(vertical = 12.dp),
        text = annotatedTermsString,
        style = BuffTheme.typography.sdk.caption.copy(
            color = BuffTheme.colors.floatingPanel.muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
        ),
        onClick = {
            annotatedTermsString
                .getStringAnnotations(clickableTextSpanTag, it, it)
                .firstOrNull()?.let { type ->
                    when (type.item) {
                        "terms" -> onNavigateToTerms()
                        "privacy" -> onNavigateToPrivacy()
                    }
                }
        }
    )
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SignInWithEmailPreview() {
    ThemeWrapper {
        Box(modifier = Modifier.height(274.dp)) {
            SignInWithEmail(
                component = PreviewUtils.getPreviewKoinComponent(),
                streamId = "",
                onBackPressed = {},
                onPasscodeRequestSuccessful = {},
                onNavigateToTerms = {},
                onNavigateToPrivacy = {},
            )
        }
    }
}
