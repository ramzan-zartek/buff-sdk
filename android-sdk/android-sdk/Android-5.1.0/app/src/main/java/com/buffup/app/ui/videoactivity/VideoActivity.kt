package com.buffup.app.ui.videoactivity

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.util.TypedValue
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.buffup.app.R
import com.buffup.app.model.SettingsRepository
import com.buffup.app.utils.Constants.STREAM_ID
import com.buffup.app.utils.Constants.STREAM_IS_VOD
import com.buffup.app.utils.Constants.STREAM_TITLE
import com.buffup.app.utils.Constants.STREAM_URL
import com.buffup.app.utils.Constants.STREAM_USE_LOCAL_FILE
import com.buffup.app.utils.ExoPlayerObserver
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.StreamManager
import com.buffup.sdk.UiManager
import com.buffup.sdk.models.stream.StreamResultListener
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.ui.BuffView
import com.buffup.sdk.ui.ChatView
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Player.STATE_READY
import com.google.android.exoplayer2.ui.PlayerView
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.Date

class VideoActivity : AppCompatActivity(), KoinComponent, PositionListener, Player.Listener {
    private lateinit var title: String
    private var isVod: Boolean = false
    private var videoUrl: String = ""
    private lateinit var streamId: String
    private var useLocalFile: Boolean = false
    private var startDateTimestamp: Long? = null

    private lateinit var expPlayerObserver: ExoPlayerObserver
    private val streamProvider = KoinSDKComponent.instanceOrNull()?.getStreamProvider()

    private val settingsRepository: SettingsRepository by inject()

    private lateinit var buffView: BuffView
    private lateinit var chatView: ChatView
    private lateinit var playerView: PlayerView
    private lateinit var threeDotMenu: View
    private lateinit var linearLayout: LinearLayout
    private lateinit var root: FrameLayout
    private lateinit var buffContainer: FrameLayout
    private var playerHeightForPortrait = 0

    private var menuConfig = MenuConfig(
        enabled = true,
        showUI = true,
        snoozed = false,
        uiCallback = false,
        loginCallback = false,
        buffVolume = 4
    )

    private var onBuffUiVisible = {
        Toast.makeText(this, "UI Visible", Toast.LENGTH_SHORT).show()
    }

    private var onBuffUiHidden = {
        Toast.makeText(this, "UI Hidden", Toast.LENGTH_SHORT).show()
    }

    private var onSignUpCallback = {
        Toast.makeText(this, "Custom login", Toast.LENGTH_SHORT).show()
    }

    lateinit var uiManager: UiManager
    lateinit var streamManager: StreamManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.FullscreenTheme)
        setContentView(R.layout.activity_video)
        calculateHeightOfPlayerForPortraitMode()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        initViews()
        uiManager = BuffSdk.ui
        streamManager = BuffSdk.stream
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        expPlayerObserver = ExoPlayerObserver(this, this)
        handleIntent()
    }

    private fun initViews() {
        buffView = findViewById(R.id.buffView)
        chatView = findViewById(R.id.chatView)
        playerView = findViewById(R.id.playerView)
        linearLayout = findViewById(R.id.linearLayout)
        root = findViewById(R.id.frameLayout)
        buffContainer = findViewById(R.id.buffContainer)
        threeDotMenu = findViewById<View?>(R.id.threeDotMenu).apply {
            setOnClickListener {
                val bottomSheet = MenuBottomSheetFragment.newInstance(menuConfig)
                bottomSheet.show(supportFragmentManager, "Menu")
                setMenuListeners(bottomSheet)
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setLandscapeConfiguration()
            enterFullScreen()
        } else {
            setPortraintConfiguration()
            exitFullScreen()
        }
    }

    private fun setLandscapeConfiguration() {
        linearLayout.removeView(playerView)
        root.addView(playerView, 0, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        threeDotMenu.isVisible = true
        chatView.layoutParams = FrameLayout.LayoutParams(toPx(CHAT_WIDTH), toPx(CHAT_HEIGHT)).apply {
            gravity = Gravity.END or Gravity.BOTTOM
        }
    }

    private fun setPortraintConfiguration() {
        root.removeView(playerView)
        linearLayout.addView(playerView, 0, LinearLayout.LayoutParams(MATCH_PARENT, playerHeightForPortrait))
        threeDotMenu.isVisible = false
        buffContainer.post {
            chatView.layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, buffContainer.height)
        }
    }

    private fun enterFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val controller: WindowInsetsController? = window.insetsController
            controller?.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            controller?.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            val decorView = window.decorView
            decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE // Set the content to appear under the system bars so that the
                    // content doesn't resize when the system bars hide and show.
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN // Hide the nav bar and status bar
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN)
        }
    }

    private fun exitFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
        } else {
            val decorView = window.decorView
            // Reset system UI visibility to show the system and navigation bars
            decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        }
    }

    private fun calculateHeightOfPlayerForPortraitMode() {
        val metrics = DisplayMetrics()
        val windowManager: WindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display: Display = windowManager.defaultDisplay
        display.getMetrics(metrics)
        val screenWidth: Int = metrics.widthPixels
        playerHeightForPortrait = (screenWidth.toFloat() * 9F / 16F).toInt()
    }

    private fun setMenuListeners(bottomSheet: MenuBottomSheetFragment) {
        with(bottomSheet) {
            onEnable = { enabled ->
                menuConfig.enabled = enabled
                if (enabled) {
                    uiManager.enableUI()
                } else {
                    uiManager.disableUI()
                }
            }
            onShowUi = { shown ->
                menuConfig.showUI = shown
                if (shown) {
                    uiManager.showUI()
                } else {
                    uiManager.hideUI()
                }
            }
            onSnooze = { snoozed ->
                menuConfig.snoozed = snoozed
                uiManager.snoozeBuffs(snoozed)
            }
            onUiCallback = { enabled ->
                menuConfig.uiCallback = enabled
                uiManager.onBuffUiVisible = if (enabled) onBuffUiVisible else null
                uiManager.onBuffUiHidden = if (enabled) onBuffUiHidden else null
            }
            onLoginCallback = { enabled ->
                menuConfig.loginCallback = enabled
                BuffSdk.onSignUp = if (enabled) onSignUpCallback else null
            }
            onVolumeChanged = { volume ->
                menuConfig.buffVolume = volume
                uiManager.setBuffSoundVolume(volume)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        buffView.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun handleIntent() {
        val bundle = intent.extras
        kotlin.runCatching {
            title = bundle?.getString(STREAM_TITLE)!!
            isVod = bundle.getBoolean(STREAM_IS_VOD)
            streamId = bundle.getString(STREAM_ID)!!
            videoUrl = bundle.getString(STREAM_URL) ?: ""
            useLocalFile = bundle.getBoolean(STREAM_USE_LOCAL_FILE, false)
        }.onFailure {
            finish()
        }.onSuccess {
            initView()
        }
    }

    private fun initView() {
        kotlin.runCatching {
            streamProvider?.getStream(streamId = streamId,
                streamResultListener = object : StreamResultListener {
                    override fun onError(t: Throwable?) {
                        Log.e("BuffApp", "Stream not found", t)
                        Toast.makeText(this@VideoActivity, "Stream not found", Toast.LENGTH_SHORT)
                            .show()
                        finish()
                    }

                    override fun onSuccess(data: StreamSummary) {
                        data.streamSourceId?.let {
                            streamManager.start(externalId = it)
                        } ?: streamManager.start(streamId = data.id)
                        root.post {
                            val heightOfChat = root.height - toPx(PLAYER_HEIGHT)
                            chatView.layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, heightOfChat)

                        }
                    }
                })


        }.onFailure {
            Log.w("BuffView init", it)
        }

        setVideoPlayer()
    }

    private fun setVideoPlayer() {
        val playerVideoUrl = videoUrl.ifEmpty {
            settingsRepository.getVideoUrl()
        }
        val localFileExists =
            listOfNotNull(resources.assets.list("")).find { it.contains("fifa_vod_short.mp4") }

        if (useLocalFile && !localFileExists.isNullOrEmpty()) {
            val localVideoUri = Uri.parse("asset:///fifa_vod_short.mp4")
            val localMediaItem = MediaItem.fromUri(localVideoUri)
            expPlayerObserver.player.setMediaItem(localMediaItem)
        } else {
            val mediaItem: MediaItem = MediaItem.fromUri(Uri.parse(playerVideoUrl))
            expPlayerObserver.player.setMediaItem(mediaItem)
        }

        expPlayerObserver.player.prepare()
        expPlayerObserver.player.addListener(this)

        playerView.keepScreenOn = true
        playerView.player = expPlayerObserver.player

        expPlayerObserver.videoProgressTracker = ProgressTracker(expPlayerObserver.player, this)
    }

    override fun onPlaybackStateChanged(state: Int) {
        super.onPlaybackStateChanged(state)
        if (state == STATE_READY) {
            startDateTimestamp = Date().time
        }
    }

    override fun progress(position: Long) {
        startDateTimestamp?.let { startDateTimestamp ->
            val currentPlaybackTimestamp =
                startDateTimestamp + position
            uiManager.provideSync(currentPlaybackTimestamp)
        }
    }

    private fun Context.toPx(dp: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp.toFloat(),
        resources.displayMetrics
    ).toInt()

    companion object {
        private const val CHAT_HEIGHT = 248
        private const val CHAT_WIDTH = 248
        private const val PLAYER_HEIGHT = 300
    }
}
