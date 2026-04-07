package com.buffup.sdk.ui.compose.globalchat

import android.content.Context
import android.content.ContextWrapper
import android.widget.FrameLayout
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.LifecycleOwner
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.extensions.injectStreamScoped
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.globalchat.GlobalChatViewModel
import com.buffup.sdk.ui.stream.StreamViewModel

internal class ChatComposeDecorView(
    context: Context,
    streamId: String
) : FrameLayout(context, null, 0), BuffKoinComponent {

    private val streamViewModel: StreamViewModel by injectStreamScoped(streamId)
    private val authViewModel: AuthViewModel by injectStreamScoped(streamId)
    private val chatViewModel: GlobalChatViewModel by injectStreamScoped(streamId)

    private val composeView: ComposeView = ComposeView(context = context)
    val chatIsVisibleState = mutableStateOf(value = false)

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
        composeView.setContent {
            ThemeWrapper(
                themeDataObservable = streamViewModel.themeData,
            ) {
                val userIsLoggedIn = authViewModel.isUserLoggedIn.value
                if (chatIsVisibleState.value) {
                    LaunchedEffect(chatViewModel, userIsLoggedIn) {
                        if (userIsLoggedIn) {
                            chatViewModel.init()
                        } else {
                            chatViewModel.release()
                        }
                    }
                    if (userIsLoggedIn) {
                        chatViewModel.uiState.observeAsState().value?.let { state ->
                            ChatComposeDecor(
                                text = state.text,
                                messages = state.messages,
                                pinnedMessage = state.pinnedMessage,
                                chatTitle = state.chatTitle,
                                userIsBanned = state.isBanned,
                                timerValue = state.timerValue,
                                showSlowMode = state.showSlowMode,
                                pinnedMessageIsExpanded = state.pinnedMessageIsExpanded,
                                error = state.error?.valueOrNull(),
                                onMessageSent = {
                                    chatViewModel.sendMessage()
                                },
                                getNextItems = {
                                    chatViewModel.getNextItems()
                                },
                                onDeleteMessage = { id: Long? ->
                                    chatViewModel.deleteMessage(id)
                                },
                                onTextChange = {
                                    chatViewModel.onTextChanged(it)
                                },
                                onPinnedMessageExpand = {
                                    chatViewModel.expandPinnedMessage(it)
                                }
                            )
                        }
                    } else {
                        BuffSdk.internalFacade.showChat(false)
                    }
                }
            }
        }
    }

    fun cleanUp() {
        chatViewModel.release()
    }
}