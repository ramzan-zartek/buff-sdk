package com.buffup.sdk.ui.compose.decor

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.compose.material.Button
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Guideline
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleOwner
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.R
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.extensions.deleteScope
import com.buffup.sdk.common.extensions.injectStreamScoped
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.BuffView
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.log.BuffLogger
import com.buffup.sdk.ui.notifications.NotificationsViewModel
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

@SuppressLint("ViewConstructor")
internal class BuffComposeDecorView(
    context: Context,
    streamId: String,
    private val screenId: String?,
    private val isSecondScreen: Boolean,
    private val qrContent: String?,
    private val theme: ThemeData
) : FrameLayout(context, null, 0), BuffKoinComponent {
    private val composeView: ComposeView = ComposeView(context = context)
    private val buffsViewModel: BuffsViewModel by injectStreamScoped(streamId)
    private val leaderBoardViewModel: LeaderBoardViewModel by injectStreamScoped(streamId)
    private val scoreViewModel: ScoreViewModel by injectStreamScoped(streamId)
    private val settingsViewModel: SettingsViewModel by injectStreamScoped(streamId)
    private val streamViewModel: StreamViewModel by injectStreamScoped(streamId)
    private val notificationsViewModel: NotificationsViewModel by injectStreamScoped(streamId)
    private val groupViewModel: GroupViewModel by injectStreamScoped(streamId)
    private val authViewModel: AuthViewModel by injectStreamScoped(streamId)

    private val buffsContainerVisibilityState = mutableStateOf(value = true)
    private val buffsMarginsState = mutableStateOf(value = PercentageMargins())
    private val buffsHorizontalAlignmentState = mutableStateOf(value = HorizontalAlignment.LEFT)
    private val buffsVerticalAlignmentState = mutableStateOf(value = VerticalAlignment.BOTTOM)
    private val contentHorizontalAlignmentState = mutableStateOf(value = HorizontalAlignment.RIGHT)
    private val contentVerticalAlignmentState = mutableStateOf(value = VerticalAlignment.TOP)
    private val decorVisibilityState = mutableStateOf(value = true)
    private val decorMarginsState = mutableStateOf(value = PercentageMargins())
    private val pointsVisibilityState = mutableStateOf(value = true)
    private val pointsBoxState = mutableStateOf(value = BoxState.Collapsed)
    private val isLeaderboardDraggableState = mutableStateOf(value = false)
    private val analytics: Analytics by KoinSDKComponent.instance().inject()
    private val refresh = mutableStateOf(value = false)
    private val hidePointsDeckState = mutableStateOf(false)
    private val shareButtonIsVisibleForBuffsState = mutableStateOf(true)

    private var job: Job = Job()
    private val scopeIO = CoroutineScope(job + Dispatchers.IO)

    init {
        addView(composeView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        val lifeCycleOwner: LifecycleOwner? = when (context) {
            is ContextWrapper ->
                context.baseContext as? LifecycleOwner
            is LifecycleOwner ->
                context
            else ->
                null
        }
        lifeCycleOwner?.let { owner ->
            composeView.setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner)
            )
        }
        streamViewModel.setInitialTheme(theme)
        composeView.setContent {
            ThemeWrapper(
                themeDataObservable = streamViewModel.themeData,
            ) {
                if (isSecondScreen) {
                    setStatusBarColor()
                }
                val collapseScoreTray = {
                    pointsBoxState.value = BoxState.Collapsed
                }
                ComposeDecor(
                    component = this,
                    streamId = streamId,
                    isSecondScreen = isSecondScreen,
                    qrContent = qrContent,
                    buffsViewModel = buffsViewModel,
                    leaderBoardViewModel = leaderBoardViewModel,
                    scoreViewModel = scoreViewModel,
                    settingsViewModel = settingsViewModel,
                    groupViewModel = groupViewModel,
                    notificationsViewModel = notificationsViewModel,
                    streamViewModel = streamViewModel,
                    buffsContainerVisibilityState = buffsContainerVisibilityState,
                    buffsMarginsState = buffsMarginsState,
                    buffsHorizontalAlignmentState = buffsHorizontalAlignmentState,
                    buffsVerticalAlignmentState = buffsVerticalAlignmentState,
                    contentHorizontalAlignmentState = contentHorizontalAlignmentState,
                    contentVerticalAlignmentState = contentVerticalAlignmentState,
                    decorVisibilityState = decorVisibilityState,
                    decorMarginsState = decorMarginsState,
                    pointsVisibilityState = pointsVisibilityState,
                    pointsBoxState = pointsBoxState,
                    hidePointsDeckState = hidePointsDeckState,
                    shareButtonIsVisibleForBuffsState = shareButtonIsVisibleForBuffsState,
                    onPointsBoxStateChanged = { boxState ->
                        pointsBoxState.value = boxState
                    },
                    onPointsClickListener = {
                        pointsBoxState.value = pointsBoxState.value.invert()
                        if (pointsBoxState.value == BoxState.Expanded) {
                            analytics.add(Analytics.MENU_SHOWN)
                        }
                    },
                    refresh = refresh,
                    isDraggable = isLeaderboardDraggableState.value,
                    onDragged = { dragAmount, itemSize, containerWidth, containerHeight ->
                        val placement = calculateNewPlacement(
                            dragAmount,
                            itemSize,
                            containerWidth,
                            containerHeight,
                            contentHorizontalAlignmentState.value,
                            contentVerticalAlignmentState.value
                        )
                        contentHorizontalAlignmentState.value = placement.horizontalAlignment
                        contentVerticalAlignmentState.value = placement.verticalAlignment
                        decorMarginsState.value = placement.percentageMargins
                    },
                    onDragEnded = {
                        streamViewModel.saveManualPositionConfig(
                            decorMarginsState.value,
                            context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT,
                            contentHorizontalAlignmentState.value,
                            contentVerticalAlignmentState.value
                        )
                    },
                    collapseScoreTray = if (pointsBoxState.value == BoxState.Collapsed) {
                        null
                    } else {
                        collapseScoreTray
                    },
                    onShareClicked = {
                        hidePointsDeckState.value = true
                        shareButtonIsVisibleForBuffsState.value = false
                    },
                    onScreenshotCaptured = { bitmap, title, horizontal ->
                        hidePointsDeckState.value = false
                        shareButtonIsVisibleForBuffsState.value = true
                        bitmap?.let {
                            scopeIO.launch {
                                shareContent(it, title, horizontal)
                            }
                        }
                    }
                )
            }
        }
    }

    internal fun init(isVod: Boolean, startTimeStamp: Long?) {
        buffsViewModel.init(isVod, startTimeStamp, screenId)
        streamViewModel.init()
        authViewModel.init()
        layoutDirection = resources.configuration.layoutDirection
    }

    internal fun setVideoProgress(time: Long) {
        buffsViewModel.setVideoProgress(time)
    }

    internal fun setTimeSync(time: Long) {
        buffsViewModel.setTimeSync(time)
    }

    internal fun cleanUp() {
        try {
            buffsViewModel.release()
            streamViewModel.release()
            leaderBoardViewModel.release()
            scoreViewModel.release()
            settingsViewModel.release()
            notificationsViewModel.release()
            groupViewModel.release()
            authViewModel.release()
        } catch (e: Exception) {
            BuffLogger.log(e.stackTraceToString())
        }
    }

    internal fun showBuffs() {
        buffsContainerVisibilityState.value = true
    }

    internal fun hideBuffs() {
        buffsContainerVisibilityState.value = false
    }

    internal fun showDecor() {
        pointsVisibilityState.value = true
        decorVisibilityState.value = true
    }

    internal fun hideDecor() {
        decorVisibilityState.value = false
        pointsBoxState.value = BoxState.Collapsed
    }

    internal fun refreshDecor() {
        refresh.value = refresh.value.not()
    }

    internal fun setBuffsHorizontalAlignment(horizontalAlignment: HorizontalAlignment) {
        buffsHorizontalAlignmentState.value = horizontalAlignment
    }

    internal fun setBuffsVerticalAlignment(verticalAlignment: VerticalAlignment) {
        buffsVerticalAlignmentState.value = verticalAlignment
    }

    internal fun setContentHorizontalAlignment(horizontalAlignment: HorizontalAlignment) {
        contentHorizontalAlignmentState.value = horizontalAlignment
    }

    internal fun setContentVerticalAlignment(verticalAlignment: VerticalAlignment) {
        contentVerticalAlignmentState.value = verticalAlignment
    }

    internal fun setLeaderboardIsDraggable(draggable: Boolean) {
        isLeaderboardDraggableState.value = draggable
    }

    internal fun setBuffsMargin(horizontalOffset: Float, verticalOffset: Float = 0F) {
        buffsMarginsState.value = PercentageMargins(
            horizontalOffset = horizontalOffset,
            verticalOffset = verticalOffset,
        )
    }

    internal fun setContentMargins(horizontalOffset: Float = 0F, verticalOffset: Float = 0F) {
        decorMarginsState.value = PercentageMargins(
            horizontalOffset = horizontalOffset,
            verticalOffset = verticalOffset,
        )
    }

    @Composable
    private fun setStatusBarColor() {
        val systemUiController = rememberSystemUiController()
        systemUiController.setSystemBarsColor(
            color = BuffTheme.colors.navBar.default.background
        )
    }

    private fun calculateNewPlacement(
        dragAmount: Offset,
        itemSize: IntSize,
        containerWidth: Float,
        containerHeight: Float,
        horizontalAlignment: HorizontalAlignment,
        verticalAlignment: VerticalAlignment
    ): ContentPlacement {
        val newHorizontalPlacement = calculateHorizontalPlacement(
            horizontalAlignment,
            containerWidth,
            itemSize.width,
            dragAmount.x
        )
        val newVerticalPlacement = calculateVerticalPlacement(
            verticalAlignment,
            containerHeight,
            itemSize.height,
            dragAmount.y
        )
        val percentageMargins = PercentageMargins(
            horizontalOffset = newHorizontalPlacement.first,
            verticalOffset = newVerticalPlacement.first
        )
        return ContentPlacement(
            percentageMargins,
            newHorizontalPlacement.second,
            newVerticalPlacement.second
        )
    }

    private fun calculateHorizontalPlacement(
        horizontalAlignment: HorizontalAlignment,
        containerWidth: Float,
        itemWidth: Int,
        dragAmount: Float
    ): Pair<Float, HorizontalAlignment> {
        if (containerWidth.isFinite().not()) {
            return 0f to horizontalAlignment
        }
        // Add or subtract dragged amount to current position and divide with container size to get percentage
        val draggedPercentageHorizontal = if (horizontalAlignment == HorizontalAlignment.LEFT) {
            dragAmount
        } else {
            -dragAmount
        } / containerWidth
        // Don't let the position go out of the screen
        val offsetX =
            (decorMarginsState.value.horizontalOffset + draggedPercentageHorizontal * 100).coerceIn(
                0F,
                (1F - itemWidth / containerWidth) * 100
            )
        val leaderboardWidth = context.resources.getDimension(R.dimen.leader_board_container_width)
        val spaceLeft = containerWidth * ((100 - offsetX) / 100)
        val fits = spaceLeft >= leaderboardWidth
        val reversedOffset = ((spaceLeft - itemWidth) / containerWidth) * 100
        val reversedSpaceLeft = containerWidth - (containerWidth * (reversedOffset / 100))
        val reversedFits = reversedSpaceLeft >= leaderboardWidth
        return if (!fits && reversedFits) {
            reversedOffset to horizontalAlignment.reverse()
        } else {
            offsetX to horizontalAlignment
        }
    }

    private fun calculateVerticalPlacement(
        verticalAlignment: VerticalAlignment,
        containerHeight: Float,
        itemHeight: Int,
        dragAmount: Float
    ): Pair<Float, VerticalAlignment> {
        if (containerHeight.isFinite().not()) {
            return 0f to verticalAlignment
        }
        // Add or subtract dragged amount to current position and divide with container size to get percentage
        val draggedPercentageVertical = if (verticalAlignment == VerticalAlignment.TOP) {
            dragAmount
        } else {
            -dragAmount
        } / containerHeight
        // Don't let the position go out of the screen
        val offsetY =
            (decorMarginsState.value.verticalOffset + draggedPercentageVertical * 100).coerceIn(
                0F,
                (1F - itemHeight / containerHeight) * 100
            )
        val leaderboardHeight =
            context.resources.getDimension(R.dimen.leader_board_container_height)
        val spaceLeft = containerHeight * ((100 - offsetY) / 100) - itemHeight
        val fits = spaceLeft >= leaderboardHeight
        val reversedOffset = (spaceLeft / containerHeight) * 100
        val reversedSpaceLeft = containerHeight - (containerHeight * (reversedOffset / 100))
        val reversedFits = reversedSpaceLeft >= leaderboardHeight
        return if (!fits && reversedFits) {
            reversedOffset to verticalAlignment.reverse()
        } else {
            offsetY to verticalAlignment
        }
    }

    internal fun snoozeBuffs(snooze: Boolean, hideUI: Boolean) {
        settingsViewModel.snoozeBuffs(snooze, hideUI)
    }

    internal fun showQR(duration: Int) {
        buffsViewModel.showQr(duration)
    }

    internal fun setBuffSoundVolume(volume: Int) {
        settingsViewModel.setBuffSoundVolume(volume)
    }

    private suspend fun shareContent(innerBitmap: Bitmap, title: String, horizontal: Boolean) {
        try {
            val density = context.resources.displayMetrics.density
            val widthPx = (if (horizontal) 858 else 480 * density).toInt()
            val heightPx = (if (horizontal) 480 else 858 * density).toInt()

            val imageRatio = innerBitmap.width.toFloat() / innerBitmap.height.toFloat()

            val inflater = LayoutInflater.from(context)
            val view = inflater.inflate(
                if (horizontal) {
                    R.layout.view_social_share_horizontal
                } else {
                    R.layout.view_social_share_vertical
                },
                null,
                false
            )

            view.measure(
                MeasureSpec.makeMeasureSpec(widthPx, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(heightPx, MeasureSpec.EXACTLY)
            )
            view.layout(0, 0, widthPx, heightPx)

            val topGuideline = view.findViewById<Guideline>(R.id.topGuideline)
            val bottomGuideline = view.findViewById<Guideline>(R.id.bottomGuideline)
            val imageView = view.findViewById<ImageView>(R.id.imageView)
            val titleTextView = view.findViewById<TextView>(R.id.titleTextView)

            val topGuidelineLayoutParams = topGuideline.layoutParams as ConstraintLayout.LayoutParams
            val topGuidelinePercent = topGuidelineLayoutParams.guidePercent

            val bottomGuidelineLayoutParams = bottomGuideline.layoutParams as ConstraintLayout.LayoutParams
            val bottomGuidelinePercent = bottomGuidelineLayoutParams.guidePercent

            val imageViewHeight = (heightPx * (bottomGuidelinePercent - topGuidelinePercent)).roundToInt()
            val newWidth = (imageRatio * imageViewHeight).roundToInt()

            imageView.layoutParams.apply {
                width = newWidth
                height = imageViewHeight
            }

            val textSizeRatio = if (horizontal) 0.066F else 0.028F

            imageView.setImageBitmap(innerBitmap)
            titleTextView.setTextSize(TypedValue.COMPLEX_UNIT_PX, heightPx * textSizeRatio)
            titleTextView.text = title

            view.requestLayout()
            view.measure(
                MeasureSpec.makeMeasureSpec(widthPx, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(heightPx, MeasureSpec.EXACTLY)
            )
            view.layout(0, 0, widthPx, heightPx)

            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)

            withContext(Dispatchers.Main) {
                shareBitmap(context, bitmap)
                imageView.setImageBitmap(null)
            }
        } catch (e: Exception) {
            BuffLogger.log(e.stackTraceToString())
        }
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap) {
        try {
            // Create a file to write the bitmap
            val file = File(context.cacheDir, "shared_image.jpg")
            val fileOutputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream)
            fileOutputStream.flush()
            fileOutputStream.close()

            // Create a content URI for the file
            val contentUri =
                FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

            // Create an Intent to share the file
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, contentUri)
                type = "image/jpeg"
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            // Start the share Intent
            context.startActivity(Intent.createChooser(shareIntent, "Share image using"))
        } catch (e: Exception) {
            // Handle the exception as needed
            e.printStackTrace()
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN && pointsBoxState.value == BoxState.Expanded) {
            pointsBoxState.value = pointsBoxState.value.invert()
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        scopeIO.cancel()
    }
}


