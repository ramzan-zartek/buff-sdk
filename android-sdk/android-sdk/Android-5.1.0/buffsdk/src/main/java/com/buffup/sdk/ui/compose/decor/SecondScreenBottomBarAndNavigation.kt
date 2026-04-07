package com.buffup.sdk.ui.compose.decor

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buffup.sdk.R
import com.buffup.sdk.common.QrUtils
import com.buffup.sdk.common.extensions.getActivity
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.ui.component.ActionButton
import com.buffup.sdk.ui.component.ActionButtonVariant
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.getPointsSuffix
import com.buffup.sdk.ui.compose.score.PointsIndicator
import com.buffup.sdk.ui.compose.topContainer.BottomBarNavigation
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.google.accompanist.navigation.material.BottomSheetNavigator
import com.google.accompanist.navigation.material.ExperimentalMaterialNavigationApi
import dev.shreyaspatil.capturable.Capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import org.koin.core.component.KoinComponent

@OptIn(ExperimentalMaterialNavigationApi::class)
@Composable
internal fun BoxScope.SecondScreenBottomBarAndNavigation(
    modifier: Modifier = Modifier,
    component: KoinComponent,
    streamId: String,
    navController: NavHostController,
    showLeaderboards: Boolean,
    bottomSheetNavigator: BottomSheetNavigator,
    scoreViewModel: ScoreViewModel,
    allowGamePoints: Boolean,
    qrContent: String?,
    onScreenshotCaptured: ((bitmap: Bitmap?, title: String) -> Unit)?
) {
    val toolbarNavController = rememberNavController()
    val context = LocalContext.current
    NavHost(navController = toolbarNavController, startDestination = "main") {
        composable("main") {
            val captureController = rememberCaptureController()
            Capturable(
                controller = captureController,
                onCaptured = { bitmap, _ ->
                    onScreenshotCaptured?.invoke(
                        bitmap?.asAndroidBitmap(),
                        context.getDynamicString(R.string.socialShare_topTheLeague)
                    )
                }
            ) {
                Column {
                    SecondScreenToolbar(
                        scoreViewModel = scoreViewModel,
                        allowGamePoints = allowGamePoints,
                        onQrCodeClicked = {
                            toolbarNavController.navigate("QR")
                        },
                        onCloseClicked = {
                            toolbarNavController.navigate("exit")
                        }
                    )
                    BottomBarNavigation(
                        modifier = modifier,
                        streamId = streamId,
                        component = component,
                        navController = navController,
                        bottomSheetNavigator = bottomSheetNavigator,
                        contentHorizontalAlignment = HorizontalAlignment.UNSPECIFIED,
                        contentVerticalAlignment = VerticalAlignment.UNSPECIFIED,
                        isSecondScreen = true,
                        showLeaderboards = showLeaderboards,
                        onExitApp = {
                            toolbarNavController.navigate("exit")
                        },
                        onShareClicked = {
                            captureController.capture()
                        }
                    )
                }
            }
        }
        qrContent?.let { qr ->
            composable("QR") {
                QrContent(qrContent = qr) {
                    toolbarNavController.popBackStack()
                }
            }
        }
        composable("exit") {
            AreYouSureYouWantToExit(
                onLeave = {
                    context.getActivity()?.finish()
                }
            ) {
                toolbarNavController.popBackStack()
            }
        }
    }
}

@Composable
private fun SecondScreenToolbar(
    scoreViewModel: ScoreViewModel,
    allowGamePoints: Boolean,
    onQrCodeClicked: () -> Unit,
    onCloseClicked: () -> Unit,
) {
    val points by scoreViewModel.points.observeAsState()
    val authUserAccount by scoreViewModel.userAccount.observeAsState()
    val pointsToShow = if (authUserAccount == null) 0 else points
    Box(
        modifier = Modifier
            .height(48.dp)
            .fillMaxWidth()
            .background(BuffTheme.colors.floatingPanel.navBar)
            .padding(horizontal = 20.dp)
    ) {
        Image(
            modifier = Modifier
                .size(18.dp)
                .align(Alignment.CenterStart)
                .clickable {
                    onQrCodeClicked.invoke()
                },
            painter = painterResource(id = R.drawable.sportbuff_ic_sample_qr),
            contentDescription = "QR code",
            colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon)
        )
        if (authUserAccount != null && allowGamePoints) {
            PointsIndicator(
                modifier = Modifier
                    .align(Alignment.Center),
                points = pointsToShow ?: 0,
                pointsSuffix = pointsToShow?.getPointsSuffix(),
                fontSize = 20.sp,
                suffixFontSize = 12.sp
            )
        }
        Image(
            modifier = Modifier
                .size(16.dp)
                .align(Alignment.CenterEnd)
                .clickable {
                    onCloseClicked.invoke()
                },
            painter = painterResource(id = R.drawable.sportbuff_ic_close),
            contentDescription = "Close",
            colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon)
        )
    }
}

@Composable
private fun QrContent(
    qrContent: String,
    onCloseClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCCF7F8F9)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth()
                .background(BuffTheme.colors.navBar.default.background)
                .padding(horizontal = 20.dp)
        ) {
            Image(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.CenterStart)
                    .clickable {
                        onCloseClicked.invoke()
                    },
                painter = painterResource(id = R.drawable.sportbuff_ic_back_arrow),
                contentDescription = "Close",
                colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon)
            )
            Text(
                modifier = Modifier
                    .wrapContentSize()
                    .align(Alignment.Center),
                text = dynamicStringResource(R.string.qr_sportbuffQRCode),
                fontWeight = FontWeight.Bold,
                color = BuffTheme.colors.floatingPanel.default.text,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(72.dp))
        Image(
            modifier = Modifier.size(279.dp),
            bitmap = QrUtils.generateQr(qrContent).asImageBitmap(),
            contentDescription = "QR code"
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp),
            text = dynamicStringResource(R.string.qr_scanQRWithAnotherDevice),
            fontFamily = BuffTheme.typography.sdk.fontFamily,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF191D23),
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AreYouSureYouWantToExit(
    onLeave: () -> Unit?,
    onCancel: () -> Boolean
) {
    Column {
        Box(
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth()
                .background(BuffTheme.colors.floatingPanel.default.background.solid())
                .padding(horizontal = 20.dp)
        )
        GradientCard(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1F)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = dynamicStringResource(R.string.exit_leaveTheStream),
                        style = BuffTheme.typography.sdk.heading.copy(
                            color = BuffTheme.colors.floatingPanel.default.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = dynamicStringResource(R.string.exit_areYouSureYouWantToLeaveTheStream),
                        style = BuffTheme.typography.sdk.title.copy(
                            color = BuffTheme.colors.floatingPanel.default.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center,
                        ),
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    val actionButtonTextStyle = BuffTheme.typography.sdk.button.copy(
                        color = BuffTheme.colors.shades.white,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = TextUnit.Unspecified,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                    ActionButton(
                        text = dynamicStringResource(id = R.string.friends_leave),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = actionButtonTextStyle.copy(
                            color = BuffTheme.colors.button.primary.text,
                        ),
                    ) {
                        onLeave.invoke()
                    }
                    ActionButtonVariant(
                        text = dynamicStringResource(id = R.string.general_cancel),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        onCancel.invoke()
                    }
                    Spacer(modifier = Modifier.weight(weight = 4F))
                }
            }
        }
    }
}
