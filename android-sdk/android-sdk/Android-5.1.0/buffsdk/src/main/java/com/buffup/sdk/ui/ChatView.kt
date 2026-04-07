package com.buffup.sdk.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.FrameLayout
import androidx.core.view.WindowCompat
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.extensions.getActivity
import com.buffup.sdk.common.extensions.injectStreamScoped
import com.buffup.sdk.common.stream.StreamInitialData
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.facade.ChatEvent
import com.buffup.sdk.facade.GeneralEvent
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.stream.StreamSummary
import com.buffup.sdk.ui.compose.globalchat.ChatComposeDecorView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ChatView @JvmOverloads constructor(
    context: Context,
    private val attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr), BuffKoinComponent {

    private var viewScope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var scopeIO: CoroutineScope? = null
    private var scopeMain: CoroutineScope? = null
    private var lanugage: Language? = null

    private var chatComposeDecorView: ChatComposeDecorView? = null

    init {
        context.getActivity()?.window?.let { WindowCompat.setDecorFitsSystemWindows(it, false) }
        listenToFacadeEvents()
    }

    private fun listenToFacadeEvents() {
        viewScope.launch {
            BuffSdk.internalFacade.generalEvents.collect {
                when (it) {
                    is GeneralEvent.EnableEvent -> {
                    }
                    is GeneralEvent.ShowEvent -> {
                    }
                    is GeneralEvent.StreamStartedEvent -> {
                        setUp(it.data)
                    }
                    GeneralEvent.StreamEndedEvent -> {
                        cleanUp()
                    }
                }
            }
        }
        viewScope.launch {
            BuffSdk.internalFacade.chatEvents.collect {
                when(it) {
                    is ChatEvent.ShowChat -> {
                        chatComposeDecorView?.chatIsVisibleState?.value = it.show
                    }
                }
            }
        }
    }

    private fun setUp(streamInitialData: StreamInitialData) {
        val streamSummary = streamInitialData.streamSummary
        initScopes(streamSummary)
        initComposeDecor(streamSummary.id)
    }

    private fun initScopes(stream: StreamSummary) {
        val streamDataStore by injectStreamScoped<SettingsDataStore>(stream.id)
        val job by injectStreamScoped<Job>(stream.id)
        scopeIO = CoroutineScope(job + Dispatchers.IO)
        scopeMain = CoroutineScope(job + Dispatchers.Main)
        scopeIO?.launch {
            streamDataStore.loadUserSettings()
                .collect { settings ->
                    this@ChatView.lanugage = settings?.language
                }
        }
    }

    private fun initComposeDecor(
        streamId: String,
    ) {
        chatComposeDecorView?.let(this::removeView)
        chatComposeDecorView = ChatComposeDecorView(
            context,
            streamId,
        ).also { view ->
            addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER))
        }
    }

    private fun cleanUp() {
        chatComposeDecorView?.cleanUp()
        chatComposeDecorView?.post {
            this.removeView(chatComposeDecorView)
            chatComposeDecorView = null
        }
        scopeIO?.cancel()
        scopeMain?.cancel()
    }

    override fun onDetachedFromWindow() {
        viewScope.cancel()
        super.onDetachedFromWindow()
    }
}