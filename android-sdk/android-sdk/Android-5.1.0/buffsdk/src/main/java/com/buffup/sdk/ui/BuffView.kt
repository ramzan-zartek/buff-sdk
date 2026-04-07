package com.buffup.sdk.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.Gravity
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.R
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.getActivity
import com.buffup.sdk.common.extensions.injectStreamScoped
import com.buffup.sdk.common.stream.StreamInitialData
import com.buffup.sdk.data.api.models.config.PositionConfig
import com.buffup.sdk.data.repositories.config.ConfigRepository
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.facade.BuffEvent
import com.buffup.sdk.facade.GeneralEvent
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.compose.decor.BuffComposeDecorView
import com.buffup.sdk.ui.model.ComponentPosition
import com.buffup.sdk.ui.theme.isPortrait
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BuffView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr), BuffKoinComponent {

    // setup from attributes
    private var votablePosition = ComponentPosition(HorizontalAlignment.LEFT, VerticalAlignment.BOTTOM, 0F, 0F)
    private var leaderboardPosition = ComponentPosition(HorizontalAlignment.RIGHT, VerticalAlignment.TOP, 0F, 0F)
    private var isLeaderboardDraggable = false

    // views
    private var composeDecorView: BuffComposeDecorView? = null

    private var viewScope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var scopeIO: CoroutineScope? = null
    private var scopeMain: CoroutineScope? = null
    private var positionConfig: PositionConfig? = null
    private var language: Language? = null

    private var buffsVisible: Boolean = true
        set(value) {
            field = value
            if (value) composeDecorView?.showBuffs()
            else composeDecorView?.hideBuffs()
        }
    private var leaderBoardVisible: Boolean = true
        set(value) {
            field = value
            if (value) composeDecorView?.showDecor()
            else composeDecorView?.hideDecor()
        }

    init {
        getAttributes(context, attrs)
        context.getActivity()?.window?.let { WindowCompat.setDecorFitsSystemWindows(it, false) }
        listenToFacadeEvents()
    }

    override fun onDetachedFromWindow() {
        BuffSdk.internalFacade.cleanUp()
        cleanUp()
        viewScope.cancel()
        super.onDetachedFromWindow()
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        this.positionConfig?.let {
            getAttributes(config = positionConfig)
            composeDecorView?.updateAttributes()
        }
        composeDecorView?.refreshDecor()
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, expected: Intent?) {
        if (requestCode != Constants.RequestCodes.AVATAR_SELECTION || resultCode != AppCompatActivity.RESULT_OK) return
    }

    private fun show() {
        buffsVisible = true
        leaderBoardVisible = true
    }

    private fun hide() {
        buffsVisible = false
        leaderBoardVisible = false
    }

    private fun provideSync(timeStamp: Long) {
        composeDecorView?.setTimeSync(timeStamp)
    }

    private fun setVideoProgress(time: Long) {
        composeDecorView?.setVideoProgress(time)
    }

    private fun snoozeBuffs(snooze: Boolean, hideUi: Boolean = false) {
        composeDecorView?.snoozeBuffs(snooze, hideUi)
    }

    private fun showQR(duration: Int = 30) {
        composeDecorView?.showQR(duration)
    }

    private fun setBuffSoundVolume(volume: Int) {
        composeDecorView?.setBuffSoundVolume(volume)
    }

    private fun enable() {
        snoozeBuffs(snooze = false, hideUi = false)
    }

    private fun disable() {
        snoozeBuffs(snooze = true, hideUi = true)
    }

    private fun setupStreamWithId(streamInitialData: StreamInitialData) {
        val streamSummary = streamInitialData.streamSummary
        initScopes(streamSummary)
        initComposeDecor(
            streamSummary.id,
            streamInitialData.isVod,
            streamInitialData.startTimeStamp,
            streamSummary.screenId,
            streamSummary.isSecondScreen,
            streamSummary.qrContent,
            streamInitialData.theme,
            streamInitialData.uiVisible
        )
    }

    private fun cleanUp() {
        composeDecorView?.cleanUp()
        composeDecorView?.post {
            this.removeView(composeDecorView)
            composeDecorView = null
        }
        scopeIO?.cancel()
        scopeMain?.cancel()
    }

    private fun initScopes(stream: StreamSummary) {
        val streamDataStore by injectStreamScoped<SettingsDataStore>(stream.id)
        val configRepository by injectStreamScoped<ConfigRepository>(stream.id)
        val job by injectStreamScoped<Job>(stream.id)
        scopeIO = CoroutineScope(job + Dispatchers.IO)
        scopeMain = CoroutineScope(job + Dispatchers.Main)

        scopeIO?.launch {
            configRepository.getPositionConfigFlow()
                .collect {
                    this@BuffView.positionConfig = it
                    getAttributes(config = it)
                    composeDecorView?.updateAttributes()
                }
        }
        scopeIO?.launch {
            configRepository.fetchPositionConfig()
        }
        scopeIO?.launch {
            streamDataStore.loadUserSettings()
                .collect { settings ->
                    this@BuffView.language = settings?.language
                    delay(2000)
                    composeDecorView?.refreshDecor()
                }
        }
        if (stream.isSecondScreen.not()) {
            scopeIO?.launch {
                configRepository.getStore().loadStreamConfig()
                    .collect {
                        withContext(Dispatchers.Main) {
                            if (it?.config?.renderSportBuffUI == false) {
                                hide()
                            } else {
                                show()
                            }
                        }
                    }
            }
        }
    }

    private fun initComposeDecor(
        streamId: String,
        isVod: Boolean,
        startTimeStamp: Long?,
        screenId: String?,
        isSecondScreen: Boolean,
        qrContent: String?,
        theme: ThemeData,
        uiVisible: Boolean
    ) {
        composeDecorView?.let(this::removeView)
        composeDecorView = BuffComposeDecorView(
            context,
            streamId,
            screenId,
            isSecondScreen,
            qrContent,
            theme
        ).also { view ->
            view.init(isVod, startTimeStamp)
            addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER))
        }
        if (uiVisible) {
            show()
        } else {
            hide()
        }
        composeDecorView?.updateAttributes()
    }

    private fun listenToFacadeEvents() {
        viewScope.launch {
            BuffSdk.internalFacade.generalEvents.collect {
                when (it) {
                    is GeneralEvent.EnableEvent -> {
                        if (it.enable) enable() else disable()
                    }
                    is GeneralEvent.ShowEvent -> {
                        if (it.show) show() else hide()
                    }
                    is GeneralEvent.StreamStartedEvent -> {
                        setupStreamWithId(it.data)
                    }
                    GeneralEvent.StreamEndedEvent -> {
                        cleanUp()
                    }
                }
            }
        }
        viewScope.launch {
            BuffSdk.internalFacade.buffEvents.collect {
                when (it) {
                    is BuffEvent.ProvideSyncEvent -> {
                        provideSync(it.timeStamp)
                    }
                    is BuffEvent.SetBuffSoundVolumeEvent -> {
                        setBuffSoundVolume(it.volume)
                    }
                    is BuffEvent.ShowQrEvent -> {
                        showQR(it.duration)
                    }
                    is BuffEvent.SnoozeBuffsEvent -> {
                        snoozeBuffs(it.snooze)
                    }
                }
            }
        }
    }

    private fun BuffComposeDecorView.updateAttributes() {
        setBuffsHorizontalAlignment(votablePosition.horizontalAlignment)
        setBuffsVerticalAlignment(votablePosition.verticalAlignment)
        setContentHorizontalAlignment(leaderboardPosition.horizontalAlignment)
        setContentVerticalAlignment(leaderboardPosition.verticalAlignment)
        setBuffsMargin(
            horizontalOffset = votablePosition.horizontalOffset,
            verticalOffset = votablePosition.verticalOffset
        )
        setContentMargins(
            horizontalOffset = leaderboardPosition.horizontalOffset,
            verticalOffset = leaderboardPosition.verticalOffset
        )
        setLeaderboardIsDraggable(isLeaderboardDraggable)
    }

    private fun getAttributes(context: Context, attrs: AttributeSet?) {
        context.obtainStyledAttributes(attrs, R.styleable.BuffView).apply {
            val votableHorizontalAlignment = getElementsHorizontalAlignment(
                attrs = this,
                id = R.styleable.BuffView_buffsVisibility,
                fallback = votablePosition.horizontalAlignment,
            )
            val leaderboardHorizontalAlignment = getElementsHorizontalAlignment(
                attrs = this,
                id = R.styleable.BuffView_menuHorizontalAlignment,
                fallback = leaderboardPosition.horizontalAlignment,
            )
            val leaderboardVerticalAlignment = getElementsVerticalAlignment(
                attrs = this,
                id = R.styleable.BuffView_menuVerticalAlignment,
                fallback = leaderboardPosition.verticalAlignment,
            )
            val leaderboardHorizontalOffset = getFloat(
                R.styleable.BuffView_menuSideMargin, leaderboardPosition.horizontalOffset,
            )
            val leaderboardVerticalOffset = getFloat(
                R.styleable.BuffView_menuTopMargin, leaderboardPosition.verticalOffset,
            )
            val votableHorizontalOffset = getFloat(
                R.styleable.BuffView_buffsSideMargin, votablePosition.horizontalOffset,
            )
            val votableVerticalOffset = getFloat(
                R.styleable.BuffView_buffsBottomMargin, votablePosition.verticalOffset,
            )
            votablePosition = votablePosition.copy(
                horizontalAlignment = votableHorizontalAlignment,
                horizontalOffset = votableHorizontalOffset,
                verticalOffset = votableVerticalOffset
            )
            leaderboardPosition = ComponentPosition(
                leaderboardHorizontalAlignment,
                leaderboardVerticalAlignment,
                leaderboardHorizontalOffset,
                leaderboardVerticalOffset
            )
            recycle()
        }
    }

    private fun getAttributes(config: PositionConfig?): Boolean {
        val positionConfig = config ?: return false
        val orientation = context.resources.configuration.orientation
        val positionConfigData = if (orientation.isPortrait()) {
            positionConfig.portraitPositionConfigData
        } else {
            positionConfig.landscapePositionConfigData
        }
        val votableConfig = positionConfigData?.votablePositionConfig
        val leaderboardConfig = positionConfigData?.leaderboardPositionConfig

        val votableHorizontalAlignment = votableConfig?.horizontalAlignment.takeUnless { position ->
            position == HorizontalAlignment.UNSPECIFIED
        } ?: votablePosition.horizontalAlignment
        val votableVerticalAlignment = votableConfig?.verticalAlignment.takeUnless { position ->
            position == VerticalAlignment.UNSPECIFIED
        } ?: votablePosition.verticalAlignment
        val leaderboardHorizontalAlignment =
            leaderboardConfig?.horizontalAlignment.takeUnless { position ->
                position == HorizontalAlignment.UNSPECIFIED
            } ?: leaderboardPosition.horizontalAlignment
        val leaderboardVerticalAlignment = leaderboardConfig?.verticalAlignment.takeUnless { position ->
            position == VerticalAlignment.UNSPECIFIED
        } ?: votablePosition.verticalAlignment
        var votableHorizontalOffset = votablePosition.horizontalOffset
        var votableVerticalOffset = votablePosition.verticalOffset
        var leaderboardHorizontalOffset = leaderboardPosition.horizontalOffset
        var leaderboardVerticalOffset = leaderboardPosition.verticalOffset
        leaderboardConfig?.horizontalOffset?.let { leaderboardHorizontalOffset = it }
        leaderboardConfig?.verticalOffset?.let { leaderboardVerticalOffset = it }
        votableConfig?.horizontalOffset?.let { votableHorizontalOffset = it }
        votableConfig?.verticalOffset?.let { votableVerticalOffset = it }
        this.votablePosition = ComponentPosition(
            votableHorizontalAlignment,
            votableVerticalAlignment,
            votableHorizontalOffset,
            votableVerticalOffset
        )
        this.leaderboardPosition = ComponentPosition(
            leaderboardHorizontalAlignment,
            leaderboardVerticalAlignment,
            leaderboardHorizontalOffset,
            leaderboardVerticalOffset
        )
        isLeaderboardDraggable = config.isLeaderboardDraggable
        return true
    }

    private fun getElementsHorizontalAlignment(
        attrs: TypedArray,
        id: Int,
        fallback: HorizontalAlignment
    ) =
        HorizontalAlignment.parse(
            attrs.getInt(id, fallback.number),
        )

    private fun getElementsVerticalAlignment(
        attrs: TypedArray,
        id: Int,
        fallback: VerticalAlignment
    ) =
        VerticalAlignment.parse(
            attrs.getInt(id, fallback.number),
        )
}
