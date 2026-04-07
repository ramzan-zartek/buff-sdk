package com.buffup.sdk.ui.globalchat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.common.SingleUseValue
import com.buffup.sdk.common.toSingleUseValue
import com.buffup.sdk.data.repositories.globalchat.GlobalChatRepository
import com.buffup.sdk.domain.model.globalchat.ChatMessage
import com.buffup.sdk.domain.model.globalchat.SlowModeLimitReachedException
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

internal class GlobalChatViewModel(
    private val globalChatRepository: GlobalChatRepository,
    private val slowModeTimer: ChatSlowModeTimer
) : BaseViewModel() {

    private val _uiState = MutableLiveData(ChatUiState())
    val uiState: LiveData<ChatUiState> = _uiState

    private var isInitialized = false
    private var parentJob: Job? = null
    private var coroutineExceptionHandler: CoroutineExceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            Timber.e(throwable.message.toString())
        }
    private var scope: CoroutineScope? = null

    fun init() {
        if (isInitialized.not()) {
            isInitialized = true
            parentJob = SupervisorJob()
            scope = CoroutineScope(Dispatchers.Main + parentJob!! + coroutineExceptionHandler)
            scope?.launch {
                globalChatRepository.messages
                    .collect { messageList ->
                        _uiState.update {
                            it.copy(messages = ArrayList(messageList))
                        }
                    }
            }
            scope?.launch {
                globalChatRepository.pinnedMessage
                    .collect { pinnedMessage ->
                        _uiState.update {
                            it.copy(pinnedMessage = pinnedMessage.chatMessage)
                        }
                    }
            }
            scope?.launch {
                globalChatRepository.chatTitle
                    .collect { chatTitle ->
                        _uiState.update {
                            it.copy(chatTitle = chatTitle)
                        }
                    }
            }
            scope?.launch {
                globalChatRepository.isBanned
                    .collect { isBanned ->
                        _uiState.update {
                            it.copy(isBanned = isBanned)
                        }
                    }
            }
            scope?.launch(Dispatchers.IO) {
                globalChatRepository.startChat()
            }
            scope?.launch(Dispatchers.IO) {
                slowModeTimer.timerValue
                    .collect { timerValue ->
                        _uiState.update {
                            it.copy(
                                timerValue = timerValue,
                                timerRunning = timerValue > 0,
                                showSlowMode = if (timerValue <= 0) false else it.showSlowMode
                            )
                        }
                    }
            }
            scope?.launch {
                globalChatRepository.chatConfig.collect { config ->
                    slowModeTimer.init(config.slowModeValue)
                    _uiState.update { it.copy(pinnedMessageIsExpanded = config.pinnedMessageIsExpanded) }
                }
            }
            slowModeTimer.init(globalChatRepository.slowModeValue)
        }
    }

    fun sendMessage() {
        scope?.launch {
            if (_uiState.value?.timerRunning == false) {
                slowModeTimer.startTimer()
                globalChatRepository.sendMessage(_uiState.value?.text ?: "")
                    .fold(
                        onSuccess = {
                            _uiState.update {
                                it.copy(text = "")
                            }
                        },
                        onFailure = {
                            if (it is SlowModeLimitReachedException) {
                                slowModeTimer.forceStartTimer(it.secondsLeft.toInt())
                                _uiState.update {
                                    it.copy(showSlowMode = true)
                                }
                            } else {
                                _uiState.update {
                                    it.copy(error = Unit.toSingleUseValue())
                                }
                            }
                        }
                    )
            } else {
                _uiState.update { it.copy(showSlowMode = true) }
            }
        }
    }

    fun getNextItems() {
        scope?.launch {
            globalChatRepository.fetchOldMessages()
        }
    }

    fun deleteMessage(id: Long?) {
        id?.let {
            viewModelScope.launch {
                val result = globalChatRepository.deleteMessage(it)
                if (result.isFailure) {
                    _uiState.update { it.copy(error = Unit.toSingleUseValue()) }
                }
            }
        }
    }

    fun expandPinnedMessage(expand: Boolean) {
        viewModelScope.launch {
            globalChatRepository.expandPinnedMessage(expand)
        }
    }

    override fun onCleared() {
        super.onCleared()
        _uiState.update { ChatUiState() }
        globalChatRepository.release()
        parentJob?.cancel()
        scope = null
        isInitialized = false
        slowModeTimer.release()
    }

    fun onTextChanged(text: String?) {
        _uiState.update {
            it.copy(text = text ?: "")
        }
    }

    private fun MutableLiveData<ChatUiState>.update(block: (uiState: ChatUiState) -> ChatUiState) {
        _uiState.value?.let { uiState ->
            this.postValue(block(uiState))
        }
    }

    data class ChatUiState(
        val text: String = "",
        val messages: List<ChatMessage> = emptyList(),
        val pinnedMessage: ChatMessage? = null,
        val chatTitle: String = "",
        val isBanned: Boolean = false,
        val timerValue: Int = 0,
        val pinnedMessageIsExpanded: Boolean = true,
        val showSlowMode: Boolean = false,
        val timerRunning: Boolean = false,
        val error: SingleUseValue<Unit>? = null
    )
}