package com.buffup.sdk.ui.compose.buff

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.DismissState
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.map
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.Constants.Animation.BUFF_FADE_OUT_ANIMATION_SPEED
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.domain.model.isVip
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.buffs.data.*
import com.buffup.sdk.ui.compose.buff.announcement.AnnouncementComponent
import com.buffup.sdk.ui.compose.buff.common.InfoPill
import com.buffup.sdk.ui.compose.buff.qr.QRComponent
import com.buffup.sdk.ui.compose.buff.question.QuestionComponent
import com.buffup.sdk.ui.compose.buff.rating.RatingComponent
import com.buffup.sdk.ui.compose.buff.slider.SliderComponent
import com.buffup.sdk.ui.compose.buff.streamwinner.StreamWinnersComponent
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.*

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun BuffCompose(
    viewModel: BuffsViewModel,
    leaderBoardViewModel: LeaderBoardViewModel,
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel,
    streamViewModel: StreamViewModel,
    buffsHorizontalAlignmentState: State<HorizontalAlignment>,
    shareIsVisibleState: State<Boolean>,
    onSignInClicked: () -> Unit,
    onEmailEditRequested: () -> Unit,
    onFriendsPageRequested: () -> Unit,
    onLanguagesPageRequested: () -> Unit,
    dismissState: DismissState,
    anchors: MutableMap<Float, DismissValue>,
    thresholds: (DismissValue, DismissValue) -> FractionalThreshold,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?, title: String) -> Unit)? = null
) {
    val displayState = viewModel.displayState.observeAsState()
    val showQrState = viewModel.showQrState.observeAsState()
    val timerState = viewModel.timerValue.observeAsState()
    val signUpConfig by streamViewModel.signUpConfig.observeAsState()

    var selectedLanguage by remember { mutableStateOf(Constants.Language.Fallback) }
    val languageSettings = settingsViewModel.languagePreference.observeAsState()
    val allowGamePoints =
        streamViewModel.streamConfig.map { it.config.allowGamePoints }.observeAsState()
    val isUserLoggedIn by authViewModel.isUserLoggedIn
    selectedLanguage = languageSettings.value ?: Constants.Language.Fallback

    val buffVisibility by buffsHorizontalAlignmentState
    val displayStateValue = displayState.value
    val showQr = showQrState.value
    val buff = displayStateValue?.buffCompiled
    val signInBannerVisible by authViewModel.signInBannerVisible
    val coroutineScope = rememberCoroutineScope()

    val opacityAnimatable = remember { Animatable(1f) }
    LaunchedEffect(buff) {
        if (buff != null) {
            opacityAnimatable.snapTo(1f)
        }
    }
    val onCloseClick: (byUser: Boolean) -> Unit = { byUser: Boolean ->
        if (byUser) {
            coroutineScope.launch {
                opacityAnimatable.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(BUFF_FADE_OUT_ANIMATION_SPEED)
                )
                viewModel.closeBuff(byUser)
            }
        } else {
            viewModel.closeBuff(byUser)
        }
    }
    if (buff != null) {
        val timer = timerState.value
        var answerIsSelected by remember { mutableStateOf(false) }
        val showTimerWarning = !answerIsSelected && !signInBannerVisible && displayStateValue.displayTimer
                && timer?.first != null && timer.first <= 6
        val context = LocalContext.current
        Timber.v("Buff type is ${buff::class.java.simpleName}")

        val buffDefaultParams = buff.generateCompilerParams(
            language = selectedLanguage,
            allowGamePoints = allowGamePoints.value ?: true
        )
        buff.buildWithParams(buffDefaultParams)
        val buffContent = @Composable {
            val buffInfoPillSignUpMessage = signUpConfig?.signUpMessages?.get()?.buffInfoPill
            when (buff) {
                is AnnouncementBuffCompiled -> AnnouncementComponent(
                    buffHorizontalAlignment = buffVisibility,
                    buff = buff,
                    timer = timer,
                    showTimerProgress = displayStateValue.displayTimer,
                    showCloseButton = displayStateValue.displayClose,
                    showShareButton = shareIsVisibleState.value,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onCloseClick = onCloseClick,
                    onLinkClick = { url ->
                        handleAnnouncementUrl(
                            url = url,
                            viewModel = viewModel,
                            settingsViewModel = settingsViewModel,
                            userIsNotLoggedIn = isUserLoggedIn.not(),
                            onSignInClicked = onSignInClicked,
                            onEmailEditRequested = onEmailEditRequested,
                            onFriendsPageRequested = onFriendsPageRequested,
                            onLanguagesPageRequested = onLanguagesPageRequested,
                            buff = buff,
                            context = context
                        )
                    },
                    onShareClicked = onShareClicked,
                    onScreenshotCaptured = {
                        onScreenshotCaptured?.invoke(it, context.getDynamicString(R.string.socialShare_letsBuffNow))
                    }
                )
                is RatingBuffCompiled -> RatingComponent(
                    buffHorizontalAlignment = buffVisibility,
                    buff = buff,
                    ratings = displayStateValue.updatedAnswers ?: buff.compiled.ratings,
                    timer = timer,
                    showTimerProgress = displayStateValue.displayTimer,
                    showTimerWarning = showTimerWarning,
                    showCloseButton = displayStateValue.displayClose,
                    showShareButton = shareIsVisibleState.value,
                    bonusPoints = displayStateValue.bonusPoints,
                    editable = displayStateValue.editable,
                    isLoggedIn = isUserLoggedIn,
                    signUpMessage = buffInfoPillSignUpMessage,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onAnswerSelectionChanged = { answer ->
                        answerIsSelected = true
                        viewModel.selectRating(answer.content.answerId)
                    },
                    onCloseClick = onCloseClick,
                    onShareClicked = onShareClicked,
                    onScreenshotCaptured = {
                        onScreenshotCaptured?.invoke(it, context.getDynamicString(R.string.socialShare_letsBuffNow))
                    },
                    onSignUpClick = onSignInClicked
                )
                is SliderBuffCompiled -> SliderComponent(
                    buffHorizontalAlignment = buffVisibility,
                    buff = buff,
                    answers = displayStateValue.updatedAnswers ?: buff.compiled.answers,
                    timer = timer,
                    showTimerProgress = displayStateValue.displayTimer,
                    showTimerWarning = showTimerWarning,
                    showCloseButton = displayStateValue.displayClose,
                    showShareButton = shareIsVisibleState.value,
                    bonusPoints = displayStateValue.bonusPoints,
                    editable = displayStateValue.editable,
                    isLoggedIn = isUserLoggedIn,
                    signUpMessage = buffInfoPillSignUpMessage,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onAnswerSelectionChanged = { answer ->
                        answerIsSelected = true
                        viewModel.selectSliderAnswer(answer.content.answerId)
                    },
                    onCloseClick = onCloseClick,
                    onShareClicked = onShareClicked,
                    onScreenshotCaptured = {
                        onScreenshotCaptured?.invoke(it, context.getDynamicString(R.string.socialShare_letsBuffNow))
                    },
                    onSignUpClick = onSignInClicked
                )
                is StreamWinnerBuffCompiled -> {
                    val leaderBoardUiState by leaderBoardViewModel.leaderBoardUIState.observeAsState()
                    if (leaderBoardUiState == null) {
                        LaunchedEffect(leaderBoardViewModel) {
                            leaderBoardViewModel.getLeaderBoardAndStandings()
                        }
                    }
                    val leaderboardId = buff.data.leaderboardId
                    val leaderboard = leaderBoardUiState?.leaderBoards?.firstOrNull { it.leaderboard.id == leaderboardId }
                    if (leaderboard != null) {
                        val streamWinnerParams = buff.generateCompilerParams(
                            language = selectedLanguage,
                            standings = leaderBoardUiState?.leaderboardsStandings?.get(leaderboardId),
                            leaderBoardName = leaderboard.leaderboard.name
                        )
                        buff.buildWithParams(streamWinnerParams)

                        StreamWinnersComponent(
                            buffHorizontalAlignment = buffVisibility,
                            buff = buff,
                            timer = timer,
                            isVip = leaderboard.leaderboard.isVip(),
                            showTimerProgress = false,
                            showCloseButton = displayStateValue.displayClose,
                            showShareButton = shareIsVisibleState.value,
                            selectedLanguage = selectedLanguage,
                            dismissState = dismissState,
                            anchors = anchors,
                            thresholds = thresholds,
                            isLoggedIn = isUserLoggedIn,
                            onCloseClick = onCloseClick,
                            onShareClicked = onShareClicked,
                            onScreenshotCaptured = {
                                onScreenshotCaptured?.invoke(it, context.getDynamicString(R.string.socialShare_checkOutMyResults))
                            }
                        )
                    }
                }
                is QuestionBuffCompiled -> QuestionComponent(
                    buffHorizontalAlignment = buffVisibility,
                    buff = buff,
                    answers = displayStateValue.updatedAnswers ?: buff.compiled.answers,
                    timer = timer,
                    showTimerProgress = displayStateValue.displayTimer,
                    showTimerWarning = showTimerWarning,
                    showCloseButton = displayStateValue.displayClose,
                    showShareButton = shareIsVisibleState.value,
                    bonusPoints = displayStateValue.bonusPoints,
                    editable = displayStateValue.editable,
                    isLoggedIn = isUserLoggedIn,
                    signUpMessage = buffInfoPillSignUpMessage,
                    dismissState = dismissState,
                    anchors = anchors,
                    thresholds = thresholds,
                    onAnswerClick = { answer ->
                        answerIsSelected = true
                        viewModel.selectAnswer(answer.content.answerId)
                    },
                    onCloseClick = onCloseClick,
                    onShareClicked = onShareClicked,
                    onScreenshotCaptured = {
                        onScreenshotCaptured?.invoke(it, context.getDynamicString(R.string.socialShare_letsBuffNow))
                    },
                    onSignUpClick = onSignInClicked
                )
            }
        }
        val content = @Composable {
            Box(modifier = Modifier.alpha(opacityAnimatable.value)) {
                buffContent()
            }
        }
        content()
    } else if (showQr?.show == true) {
        QRComponent(bitmap = showQr.qrData, taglines = showQr.taglines)
    }
}

private fun handleAnnouncementUrl(
    url: String,
    viewModel: BuffsViewModel,
    settingsViewModel: SettingsViewModel,
    userIsNotLoggedIn: Boolean,
    onSignInClicked: () -> Unit,
    onEmailEditRequested: () -> Unit,
    onFriendsPageRequested: () -> Unit,
    onLanguagesPageRequested: () -> Unit,
    buff: AnnouncementBuffCompiled,
    context: Context
) {
    val isDeepLink = url.toUri().scheme?.startsWith("sportbuff") == true
    if (isDeepLink) {
        try {
            val uri = Uri.parse(url)
            when (uri.host?.lowercase(Locale.ENGLISH)) {
                "mute" -> {
                    settingsViewModel.updateSettings(isMuted = true)
                }
                "unmute" -> {
                    settingsViewModel.updateSettings(isMuted = false)
                }
                "snooze" -> {
                    settingsViewModel.snoozeBuffs()
                }
                "login" -> {
                    if (userIsNotLoggedIn) {
                        onSignInClicked()
                    }
                }
                "email" -> {
                    onEmailEditRequested()
                }
                "friends" -> {
                    onFriendsPageRequested()
                }
                "language" -> {
                    onLanguagesPageRequested()
                }
            }
        } catch (ex: Exception) {
            Timber.e(ex)
        }
    } else {
        viewModel.announcementClicked(url, context)
    }
    viewModel.closeBuff(byUser = true)
}
