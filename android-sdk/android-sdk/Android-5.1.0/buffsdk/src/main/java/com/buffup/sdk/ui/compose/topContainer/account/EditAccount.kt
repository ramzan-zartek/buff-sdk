package com.buffup.sdk.ui.compose.topContainer.account

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.map
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.common.extensions.isEmailAddressValid
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.component.ActionImageButton
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.gesturesDisabled
import com.buffup.sdk.ui.compose.topContainer.common.BoxOutlinedTextField
import com.buffup.sdk.ui.compose.topContainer.login.SignInBannerFlex
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

@Composable
internal fun EditAccount(
    streamId: String,
    component: KoinComponent,
    onEmailUpdateRequested: (email: String) -> Unit,
    onProfilePictureClicked: () -> Unit,
    onSignInClicked: () -> Unit,
) {
    val accountViewModel = remember { component.get<AccountViewModel>() }
    val streamViewModel = remember { component.getStreamScoped<StreamViewModel>(streamId) }
    val authViewModel = remember { component.getStreamScoped<AuthViewModel>(streamId) }
    val leaderBoardViewModel = remember { component.getStreamScoped<LeaderBoardViewModel>(streamId) }
    val signInBannerVisible by authViewModel.signInBannerVisible
    val signUpConfig by streamViewModel.signUpConfig.observeAsState()
    val signUpMessages = signUpConfig?.signUpMessages
    DisposableEffect(Unit) {
        onDispose {
            accountViewModel.release()
        }
    }
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = TopStartRoundedCornerShape()
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .gesturesDisabled(disabled = signInBannerVisible),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TitleBar()
            EditAccount(
                accountViewModel = accountViewModel,
                streamViewModel = streamViewModel,
                leaderBoardViewModel = leaderBoardViewModel,
                onEmailUpdateRequested = onEmailUpdateRequested,
                onProfilePictureClicked = onProfilePictureClicked,
                signInBannerVisible = signInBannerVisible
            )
        }
        if (signInBannerVisible) {
            SignInBannerFlex(
                modifier = Modifier
                    .fillMaxWidth(),
                blurBackground = true,
                onSignInClicked = onSignInClicked,
                signUpMessage = signUpMessages?.get()?.profileTab
            )
        }
    }
}

@Composable
private fun TitleBar() {
    AlignedTitleTopBar(
        title = dynamicStringResource(id = R.string.general_profile),
        titleTextAlign = TextAlign.Center,
        showBackArrow = false
    )
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun EditAccount(
    accountViewModel: AccountViewModel,
    streamViewModel: StreamViewModel,
    leaderBoardViewModel: LeaderBoardViewModel,
    onEmailUpdateRequested: (email: String) -> Unit,
    onProfilePictureClicked: () -> Unit,
    signInBannerVisible: Boolean
) {
    val authUser by accountViewModel.authUserAccount.collectAsState(initial = null)
    val authUserAccount = authUser
    if (authUserAccount == null && !signInBannerVisible) {
        return
    }

    val canEditUser =
        streamViewModel.streamConfig.map { it.config.allowProfileEdit }.observeAsState()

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
    Column(
        modifier = Modifier
            .fillMaxWidth(fraction = 0.7F)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatar(
            authUserAccount = authUserAccount,
            editable = canEditUser,
            onProfilePictureClicked = onProfilePictureClicked
        )
        Spacer(modifier = Modifier.height(8.dp))
        DisplayNameTextField(
            authUserAccount = authUserAccount,
            focusRequester = focusRequester,
            isEditable = (canEditUser.value ?: true) && authUserAccount?.moderated?.not() == true,
            onFocusChanged = onTextFieldFocusChanged,
            onValueUpdate = { displayName ->
                accountViewModel.updateDisplayName(
                    displayName = displayName,
                    onSuccess = {
                        leaderBoardViewModel.updateCurrentDisplayName(displayName)
                        leaderBoardViewModel.refresh()
                    }
                )
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        EmailTextField(
            authUserAccount = authUserAccount,
            focusRequester = focusRequester,
            onFocusChanged = onTextFieldFocusChanged,
            isEditable = true,
            onValueUpdate = { email ->
                accountViewModel.requestOneTimePassword(
                    email = email,
                    onSuccess = { onEmailUpdateRequested(email) },
                    onError = { onEmailUpdateRequested(email) },
                )
            }
        )
    }
}

@Composable
private fun ProfileAvatar(
    authUserAccount: AuthUserAccount?,
    editable: State<Boolean?>,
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
            if (editable.value != false) {
                ActionImageButton(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.sportbuff_ic_camera),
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
}

@Composable
private fun DisplayNameTextField(
    key: String = "displayName",
    authUserAccount: AuthUserAccount?,
    focusRequester: FocusRequester,
    isEditable: Boolean,
    onFocusChanged: (key: String, focused: Boolean) -> Unit,
    onValueUpdate: (value: String) -> Unit,
) {
    var textValue by remember { mutableStateOf(authUserAccount?.displayName.orEmpty()) }
    var lastUpdatedValue by remember { mutableStateOf(textValue) }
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
                onValueUpdate(text)
            }
        }
    }
    BoxOutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        label = dynamicStringResource(id = R.string.general_name),
        value = textValue,
        error = errorMessage,
        readOnly = isReadOnly,
        isEditable = isEditable,
        keyboardActions = KeyboardActions(
            onDone = {
                onSubmit(textValue)
                onFocusChanged(key, false)
            },
        ),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done,
        ),
        focusRequester = focusRequester,
        onValueChange = { text ->
            textValue = text.trim()
            errorMessage = null
        },
        onEdit = { setReadOnly(false) },
        onSubmit = { onSubmit(it) },
        onCancel = {
            setReadOnly(true)
            textValue = lastUpdatedValue
            errorMessage = null
        },
    )
}

@Composable
private fun EmailTextField(
    key: String = "email",
    authUserAccount: AuthUserAccount?,
    focusRequester: FocusRequester,
    onFocusChanged: (key: String, focused: Boolean) -> Unit,
    onValueUpdate: (value: String) -> Unit,
    isEditable: Boolean,
) {
    var textValue by remember { mutableStateOf(authUserAccount?.email.orEmpty()) }
    var lastUpdatedValue by remember { mutableStateOf(textValue) }
    var isReadOnly by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val errorMessageInvalidEmail = dynamicStringResource(id = R.string.error_validEmail)

    val setReadOnly = { readOnly: Boolean ->
        isReadOnly = readOnly
        if (readOnly) onFocusChanged(key, false)
        else onFocusChanged(key, true)
    }

    val onSubmit = { text: String ->
        if (text.isEmailAddressValid()) {
            setReadOnly(true)
            lastUpdatedValue = text
            onValueUpdate(text)
        } else {
            errorMessage = errorMessageInvalidEmail
        }
    }
    BoxOutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        label = dynamicStringResource(id = R.string.general_email),
        value = textValue,
        error = errorMessage,
        readOnly = isReadOnly,
        isEditable = isEditable,
        keyboardActions = KeyboardActions(
            onDone = {
                onSubmit(textValue)
                onFocusChanged(key, true)
            },
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
        ),
        focusRequester = focusRequester,
        onValueChange = { text ->
            textValue = text.trim()
            errorMessage = null
        },
        onEdit = { setReadOnly(false) },
        onSubmit = { onSubmit(it) },
        onCancel = {
            setReadOnly(true)
            textValue = lastUpdatedValue
            errorMessage = null
        },
    )
}
