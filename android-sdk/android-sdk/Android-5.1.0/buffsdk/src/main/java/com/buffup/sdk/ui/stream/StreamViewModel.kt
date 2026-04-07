package com.buffup.sdk.ui.stream

import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.Analytics.Companion.CHAT_WINDOW_HIDDEN
import com.buffup.sdk.common.analytics.Analytics.Companion.CHAT_WINDOW_SHOWN
import com.buffup.sdk.data.SimpleSubscriptionEventListener
import com.buffup.sdk.data.api.models.config.ComponentPositionConfig
import com.buffup.sdk.data.api.models.config.StreamConfig
import com.buffup.sdk.data.api.models.socket.SocketMessage
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.repositories.clientconfig.ClientConfigRepository
import com.buffup.sdk.data.repositories.config.ConfigRepository
import com.buffup.sdk.data.repositories.globalchat.GlobalChatRepository
import com.buffup.sdk.data.repositories.reactions.ReactionsRepository
import com.buffup.sdk.data.repositories.themes.ThemesRepository
import com.buffup.sdk.domain.model.*
import com.buffup.sdk.domain.model.globalchat.ChatConfig
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.models.config.SdkConfig
import com.buffup.sdk.models.config.SignUpConfig
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.base.BaseViewModel
import com.buffup.sdk.ui.compose.decor.PercentageMargins
import com.buffup.sdk.ui.compose.reactions.ReactionUiModel
import com.google.gson.Gson
import io.github.centrifugal.centrifuge.SubscriptionEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

internal class StreamViewModel(
    private val configRepository: ConfigRepository,
    private val themesRepository: ThemesRepository,
    private val clientConfigRepository: ClientConfigRepository,
    private val reactionsRepository: ReactionsRepository,
    private val globalChatRepository: GlobalChatRepository,
    private val channelManager: ChannelManager,
    private val analytics: Analytics,
    private val streamId: String,
    private val clientName: String,
    val gson: Gson
) : BaseViewModel() {

    private var channelSubscriber: SubscriptionEventListener? = object : SimpleSubscriptionEventListener() {

        override fun onMessageReceived(socketMessage: String, data: ByteArray) {
            val message = gson.fromJson(socketMessage, SocketMessage::class.java)
            if (message is SocketMessage.StreamConfig) {
                viewModelScope.launch(Dispatchers.IO) {
                    configRepository.getStreamConfig()
                }
            }
        }
    }

    private val _streamConfig = MutableLiveData<StreamConfig>()
    val streamConfig: LiveData<StreamConfig> = _streamConfig

    private val _themeData = MutableLiveData<ThemeData>()
    val themeData: LiveData<ThemeData> = _themeData

    private val _sdkConfig = MutableLiveData<SdkConfig>()
    val sdkConfig: LiveData<SdkConfig> = _sdkConfig

    private val _signUpConfig = MutableLiveData<SignUpConfig>()
    val signUpConfig: LiveData<SignUpConfig> = _signUpConfig

    private val _reactionsConfig = MutableLiveData<ReactionsConfig>()
    val reactionsConfig: LiveData<ReactionsConfig> = _reactionsConfig

    private val _chatConfig = MutableLiveData<ChatConfig>()
    val chatConfig: LiveData<ChatConfig> = _chatConfig

    private val _reactions = MutableLiveData<List<ReactionUiModel>>()
    val reactions: LiveData<List<ReactionUiModel>> = _reactions

    fun init() {
        observeStreamConfig()
        fetchClientConfig()
        fetchAvailableReactions()
        observeReactions()
        observeChat()
        channelSubscriber?.let {
            channelManager.addChannelSubscription(
                channel = "broadcaster.${clientName.lowercase()}.streams.$streamId",
                subListener = it
            )
        }
    }

    fun setInitialTheme(themeData: ThemeData) {
        _themeData.postValue(themeData)
    }

    private fun observeStreamConfig() {
        viewModelScope.launch {
            configRepository.getStore().loadStreamConfig().catch { ex ->
                Timber.e(ex)
            }.collect { streamConfig ->
                _streamConfig.value = streamConfig
                val themeName = streamConfig?.config?.theme
                if (themeData.value?.name != themeName && themeName != null) {
                    val theme = themesRepository.getTheme(themeName)
                    _themeData.postValue(theme)
                }
            }
        }
    }

    private fun fetchClientConfig() {
        viewModelScope.launch {
            clientConfigRepository.fetchClientConfig()
        }
        viewModelScope.launch {
            clientConfigRepository.getStore().loadSignUpConfig().collect { signUpConfig ->
                signUpConfig?.let {
                    Constants.Url.PRIVACY_POLICY = it.privacyPolicyUrl
                    Constants.Url.TERMS_OF_SERVICE = it.termsOfServiceUrl
                    _signUpConfig.postValue(it)
                }
            }
        }
        viewModelScope.launch {
            clientConfigRepository.getStore().loadSdkConfig().collect { sdkConfig ->
                sdkConfig?.let {
                    this@StreamViewModel._sdkConfig.postValue(it)
                }
            }
        }
    }

    private fun fetchAvailableReactions() {
        viewModelScope.launch {
            reactionsRepository.fetchAvailableReactions()
                .collect {
                    _reactionsConfig.postValue(it)
                }
        }
    }

    private fun observeReactions() {
        viewModelScope.launch(Dispatchers.IO) {
            reactionsRepository.fetchReactions()
                .collect {
                    _reactions.postValue(it.mapToUiModel())
                }
        }
        viewModelScope.launch(Dispatchers.IO) {
            reactionsRepository.observeReactionConfigChanges()
        }
    }

    fun saveManualPositionConfig(
        margins: PercentageMargins,
        isPortrait: Boolean,
        horizontalAlignment: HorizontalAlignment,
        verticalAlignment: VerticalAlignment
    ) {
        viewModelScope.launch {
            val component = ComponentPositionConfig(
                horizontalAlignment = horizontalAlignment,
                verticalAlignment = verticalAlignment,
                horizontalOffset = margins.horizontalOffset,
                verticalOffset = margins.verticalOffset
            )
            if (isPortrait) {
                configRepository.saveComponentPositionConfigForPortrait(component)
            } else {
                configRepository.saveComponentPositionConfigForLandscape(component)
            }
        }
    }

    fun sendReaction(reaction: Reaction) {
        viewModelScope.launch {
            reactionsRepository.sendReaction(reaction)
        }
    }

    private fun observeChat() {
        viewModelScope.launch {
            globalChatRepository.observeConfigUpdates()
        }
        viewModelScope.launch {
            globalChatRepository.chatConfig.collect {
                _chatConfig.postValue(it)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        channelSubscriber = null
    }

    fun onChatWindowDisplayed(chatIsDisplayed: Boolean) {
        analytics.track(if (chatIsDisplayed) CHAT_WINDOW_SHOWN else CHAT_WINDOW_HIDDEN)
    }
}

internal fun List<ReactionEntity>.mapToUiModel(): List<ReactionUiModel> {
    return this.map {
        val imageSize = when (it.size) {
            ReactionSize.SMALL -> 24.dp
            ReactionSize.MEDIUM -> 36.dp
            ReactionSize.LARGE -> 48.dp
            ReactionSize.XLARGE -> 60.dp
        }
        val speed = when (it.speed) {
            ReactionSpeed.SLOW -> 0.8F
            ReactionSpeed.NORMAL -> 1F
            ReactionSpeed.FAST -> 1.25F
        }
        ReactionUiModel(
            id = it.id,
            imageUrl = it.url,
            bitmap = it.bitmap,
            size = imageSize,
            speed = speed,
            startPositionPercentage = it.startingPositionPercentage,
            delay = it.delay,
            isLocal = it.isLocal
        )
    }
}
