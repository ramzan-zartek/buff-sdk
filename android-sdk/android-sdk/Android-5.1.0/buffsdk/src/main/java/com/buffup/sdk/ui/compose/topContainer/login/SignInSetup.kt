package com.buffup.sdk.ui.compose.topContainer.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.component.ActionImageButton
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.topContainer.common.BoxOutlinedTextField
import com.buffup.sdk.ui.compose.topContainer.common.TextMessageError
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

@Composable
internal fun SignInSetup(
    component: KoinComponent,
    onSetupComplete: () -> Unit,
    onProfilePictureClicked: () -> Unit
) {
    val accountViewModel = remember { component.get<AccountViewModel>() }
    DisposableEffect(Unit) {
        onDispose {
            accountViewModel.release()
        }
    }
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TitleBar()
            Spacer(modifier = Modifier.height(16.dp))
            EditAccount(
                accountViewModel = accountViewModel,
                onSetupComplete = onSetupComplete,
                onProfilePictureClicked = onProfilePictureClicked
            )
        }
    }
}

@Composable
private fun TitleBar() {
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        modifier = Modifier,
        text = dynamicStringResource(id = R.string.auth_welcomeTitle),
        style = BuffTheme.typography.sdk.heading.copy(
            color = BuffTheme.colors.floatingPanel.default.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 24.sp,
            textAlign = TextAlign.Center,
        ),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        modifier = Modifier,
        text = dynamicStringResource(id = R.string.auth_chooseNameAndPicture),
        style = BuffTheme.typography.sdk.body.copy(
            color = BuffTheme.colors.floatingPanel.default.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
        ),
    )
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun EditAccount(
    accountViewModel: AccountViewModel,
    onSetupComplete: () -> Unit,
    onProfilePictureClicked: () -> Unit
) {
    val authUser by accountViewModel.authUserAccount.collectAsState(initial = null)
    val authUserAccount = authUser ?: return

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    var focusedTextField by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val onTextFieldFocusChanged: (String, Boolean) -> Unit = { key: String, focused: Boolean ->
        if (focused) {
            focusedTextField = key
            focusRequester.requestFocus()
            keyboardController?.show()
        } else if (focusedTextField == key) {
            focusedTextField = null
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    var displayName by remember { mutableStateOf(authUser?.displayName.orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val genericErrorMessage = dynamicStringResource(id = R.string.error_unknown)
    val errorMessageTooShort = dynamicStringResource(
        id = R.string.validation_minName, Constants.MIN_LENGTH_DISPLAY_NAME
    )

    Column(
        modifier = Modifier
            .fillMaxWidth(fraction = 0.7F)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatar(
            authUserAccount = authUser,
            onProfilePictureClicked = onProfilePictureClicked
        )
        Spacer(modifier = Modifier.height(8.dp))
        DisplayNameTextField(
            value = displayName,
            focusRequester = focusRequester,
            isEditable = !authUserAccount.moderated,
            onFocusChanged = onTextFieldFocusChanged,
            onValueChanged = { name ->
                displayName = name
                accountViewModel.updateDisplayName(
                    displayName = displayName,
                    onError = {
                        errorMessage = genericErrorMessage
                    }
                )
            },
        )
        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            TextMessageError(
                message = errorMessage.orEmpty(),
                imageResId = R.drawable.sportbuff_ic_info,
                imageContentDescription = dynamicStringResource(id = R.string.general_info)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            modifier = Modifier.fillMaxWidth(fraction = 1F),
            colors = BuffButtonDefaults.primaryButtonColors(),
            contentPadding = PaddingValues(
                horizontal = 8.dp,
                vertical = 4.dp,
            ),
            onClick = {
                onSetupComplete.invoke()
            },
        ) {
            Text(
                text = dynamicStringResource(id = R.string.general_finish),
                style = BuffButtonDefaults.primaryButtonTextStyle().copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ProfileAvatar(
    authUserAccount: AuthUserAccount?,
    onProfilePictureClicked: () -> Unit
) {
    Box(contentAlignment = Alignment.TopEnd) {
        Image(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(data = authUserAccount?.avatarURL.orEmpty())
                    .apply(block = fun ImageRequest.Builder.() {
                        placeholder(R.drawable.sportbuff_ic_user_avatar)
                        error(R.drawable.sportbuff_ic_user_avatar)
                        transformations(CircleCropTransformation())
                    })
                    .build()
            ),
            contentDescription = authUserAccount?.displayName.orEmpty(),
        )
        Column {
            Spacer(modifier = Modifier.height(24.dp))
            ActionImageButton(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.sportbuff_ic_camera),
                colors = BuffButtonDefaults.tertiaryButtonColors(),
                backgroundShape = CircleShape,
                imageModifier = Modifier.size(10.dp),
                contentDescription = dynamicStringResource(id = R.string.settings_edit),
                onClick = {
                    onProfilePictureClicked.invoke()
                },
            )
        }
    }
}

@Composable
private fun DisplayNameTextField(
    key: String = "displayName",
    value: String,
    focusRequester: FocusRequester,
    isEditable: Boolean,
    onFocusChanged: (key: String, focused: Boolean) -> Unit,
    onValueChanged: (value: String) -> Unit,
) {
    var lastUpdatedValue by remember { mutableStateOf(value) }
    var isReadOnly by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val errorMessageTooShort = dynamicStringResource(
        id = R.string.validation_minName, Constants.MIN_LENGTH_DISPLAY_NAME
    )
    val errorMessageTooLong = dynamicStringResource(
        id = R.string.validation_maxName, Constants.MAX_LENGTH_DISPLAY_NAME
    )

    val setReadOnly = { readOnly: Boolean ->
        isReadOnly = readOnly
        if (readOnly) onFocusChanged(key, false)
        else onFocusChanged(key, true)
    }

    val onSubmit = { text: String ->
        when {
            text.length < Constants.MIN_LENGTH_DISPLAY_NAME ->
                errorMessage = errorMessageTooShort
            text.length > Constants.MAX_LENGTH_DISPLAY_NAME ->
                errorMessage = errorMessageTooLong
            else -> {
                setReadOnly(true)
                lastUpdatedValue = text
                // Update account value email with accountEmail
            }
        }
    }
    BoxOutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        label = dynamicStringResource(id = R.string.general_name),
        value = value,
        error = errorMessage,
        readOnly = isReadOnly,
        isEditable = isEditable,
        keyboardActions = KeyboardActions(
            onDone = {
                onSubmit(value)
                onFocusChanged(key, false)
            },
        ),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done,
        ),
        focusRequester = focusRequester,
        onValueChange = { text ->
            onValueChanged(text.trim())
            errorMessage = null
        },
        onEdit = { setReadOnly(false) },
        onSubmit = { onSubmit(it) },
        onCancel = {
            setReadOnly(true)
            onValueChanged(lastUpdatedValue)
            errorMessage = null
        },
    )
}
