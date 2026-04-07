package com.buffup.sdk.ui.compose.topContainer.login

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalFocusManager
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
import com.buffup.sdk.common.extensions.clearFocusOnKeyboardDismiss
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.topContainer.common.TextMessageError
import com.buffup.sdk.ui.compose.topContainer.common.TextMessageNeutral
import com.buffup.sdk.ui.theme.BuffTheme

private const val MAX_LETTER_IN_PASSCODE = 6

data class PasscodeStateHolder(
    val successMessage: String? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val invalid: Boolean = false,
    @DrawableRes val icon: Int? = null
)

@Composable
internal fun SignInWithEmailPasscode(
    emailAddress: String,
    passcodeStateHolder: MutableState<PasscodeStateHolder>,
    onBackPressed: () -> Unit,
    onPasscodeResend: (String) -> Unit,
    onPasscodeComplete: (String, String) -> Unit,
) {
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Content(
            emailAddress = emailAddress,
            passcodeStateHolder = passcodeStateHolder,
            onBackPressed = onBackPressed,
            onPasscodeResend = onPasscodeResend,
            onPasscodeComplete = onPasscodeComplete,
        )
    }
}

@Composable
private fun Content(
    emailAddress: String,
    passcodeStateHolder: MutableState<PasscodeStateHolder>,
    onBackPressed: () -> Unit,
    onPasscodeResend: (String) -> Unit,
    onPasscodeComplete: (String, String) -> Unit,
) {
    val passcodeState by passcodeStateHolder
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
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = dynamicStringResource(id = R.string.auth_enterPasscode),
                style = BuffTheme.typography.sdk.heading.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 21.6.sp,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                modifier = Modifier.padding(horizontal = 8.dp),
                text = buildAnnotatedString {
                    val message = dynamicStringResource(
                        id = R.string.auth_sentOTP, emailAddress
                    )
                    append(message)
                    val indexOfEmailAddress = message.indexOf(emailAddress)
                    addStyle(
                        style = SpanStyle(fontWeight = FontWeight.SemiBold),
                        start = indexOfEmailAddress,
                        end = indexOfEmailAddress + emailAddress.length,
                    )
                },
                style = BuffTheme.typography.sdk.body.copy(
                    color = BuffTheme.colors.floatingPanel.default.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            PasscodeRow(
                modifier = Modifier.fillMaxWidth(fraction = 0.7F),
                isErrorVisible = passcodeState.invalid,
                onPasscodeComplete = { code ->
                    onPasscodeComplete(emailAddress, code)
                },
                onErrorStateChanged = { value ->
                    passcodeStateHolder.value = PasscodeStateHolder(
                        invalid = value,
                    )
                },
            )
            if (!passcodeState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                TextMessageError(
                    message = passcodeState.errorMessage.orEmpty(),
                    imageResId = R.drawable.sportbuff_ic_info,
                    imageContentDescription = dynamicStringResource(id = R.string.general_info)
                )
            } else if (!passcodeState.infoMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                TextMessageNeutral(
                    message = passcodeState.infoMessage.orEmpty(),
                )
            } else if (!passcodeState.successMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    passcodeState.icon?.let { iconRes ->
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = "Sent",
                            colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.accent.default.background)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    TextMessageNeutral(
                        message = passcodeState.successMessage.orEmpty(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                modifier = Modifier.clickable { onPasscodeResend(emailAddress) },
                text = dynamicStringResource(id = R.string.auth_resendPasscode),
                style = BuffTheme.typography.sdk.button.copy(
                    color = BuffTheme.colors.floatingPanel.linkButton,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    textDecoration = TextDecoration.Underline,
                ),
            )
        }
    }
}

@Composable
private fun PasscodeRow(
    modifier: Modifier,
    isErrorVisible: Boolean,
    onPasscodeComplete: (String) -> Unit,
    onErrorStateChanged: (Boolean) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    if (code.length >= MAX_LETTER_IN_PASSCODE) {
        LaunchedEffect(code) {
            focusManager.clearFocus()
            onPasscodeComplete(code)
        }
    }

    Box(
        modifier = modifier
            .width(IntrinsicSize.Max)
            .height(IntrinsicSize.Max),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (index in 0 until MAX_LETTER_IN_PASSCODE) {
                PasscodeField(
                    letter = code.getOrNull(index),
                    highlightError = isErrorVisible,
                    isFirstLetter = index == 0,
                )
            }
        }
        BasicTextField(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(0F)
                .clearFocusOnKeyboardDismiss(),
            value = code,
            onValueChange = { text ->
                if (text.length <= MAX_LETTER_IN_PASSCODE) {
                    code = text
                    onErrorStateChanged(false)
                }
            },
            singleLine = true,
            maxLines = 1,
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                },
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
        )
    }
    if (isErrorVisible) {
        TextMessageError(
            message = dynamicStringResource(id = R.string.auth_errors_invalidPasscode),
            imageResId = R.drawable.sportbuff_ic_info,
            imageContentDescription = dynamicStringResource(id = R.string.general_info)
        )
    }
}

@Composable
private fun RowScope.PasscodeField(
    modifier: Modifier = Modifier,
    letter: Char?,
    highlightError: Boolean,
    isFirstLetter: Boolean,
) {
    val backgroundShape = RoundedCornerShape(size = 4.dp)
    if (!isFirstLetter) {
        Spacer(modifier = Modifier.width(6.dp))
    }
    Column(
        modifier = modifier.weight(1F),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio = 0.75F, matchHeightConstraintsFirst = false)
                .border(
                    width = 1.dp,
                    color = if (highlightError) BuffTheme.colors.floatingPanel.semantic.error
                    else Color.Transparent,
                    shape = backgroundShape,
                )
                .background(
                    color = BuffTheme.colors.shades.white,
                    shape = backgroundShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letter?.toString().orEmpty(),
                style = BuffTheme.typography.sdk.body.copy(
                    color = Color(color = 0xFF191C1F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                ),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .border(
                    width = 0.5.dp,
                    color = when {
                        highlightError -> BuffTheme.colors.floatingPanel.semantic.error
                        letter == null -> BuffTheme.colors.shades.white
                        else -> BuffTheme.colors.floatingPanel.accent.default.background
                    },
                    shape = backgroundShape,
                )
                .background(
                    color = when {
                        highlightError -> BuffTheme.colors.floatingPanel.semantic.error
                        letter == null -> BuffTheme.colors.shades.white
                        else -> BuffTheme.colors.floatingPanel.accent.default.background
                    },
                    shape = backgroundShape,
                )
        )
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SignInWithEmailPasscodePreview() {
    ThemeWrapper {
        Box(modifier = Modifier.height(274.dp)) {
            SignInWithEmailPasscode(
                emailAddress = "RSanchez70@gmail.com",
                passcodeStateHolder = remember { mutableStateOf(PasscodeStateHolder()) },
                onBackPressed = {},
                onPasscodeResend = {},
                onPasscodeComplete = { _, _ -> },
            )
        }
    }
}
