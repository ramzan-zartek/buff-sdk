package com.buffup.sdk.di

import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.getStreamScope
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.account.AvatarsViewModel
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.buffs.BuffsViewModel
import com.buffup.sdk.ui.buffs.managers.BuffsAnswerStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsAnswerStateManagerImpl
import com.buffup.sdk.ui.buffs.managers.BuffsDisplayStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsDisplayStateManagerImpl
import com.buffup.sdk.ui.buffs.managers.BuffsTimerStateManager
import com.buffup.sdk.ui.buffs.managers.BuffsTimerStateManagerImpl
import com.buffup.sdk.ui.globalchat.ChatSlowModeTimer
import com.buffup.sdk.ui.globalchat.ChatSlowModeTimerImpl
import com.buffup.sdk.ui.globalchat.GlobalChatViewModel
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.notifications.NotificationsViewModel
import com.buffup.sdk.ui.points.ScoreViewModel
import com.buffup.sdk.ui.qr.ScanQRCodeViewModel
import com.buffup.sdk.ui.settings.SettingsViewModel
import com.buffup.sdk.ui.static.StaticResourcesViewModel
import com.buffup.sdk.ui.stream.StreamViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal val viewModelModule = module {

    factory {
        AccountViewModel(
            workDispatcher = get(),
            userDataStore = get(),
            accountRepository = get(),
            authRepository = get(),
        )
    }

    factory {
        AvatarsViewModel(
            application = get(),
            workDispatcher = get(),
            assetsRepository = get(),
            userDataStore = get()
        )
    }

    factory {
        StaticResourcesViewModel(
            workDispatcher = get(),
            resourcesRepository = get(),
        )
    }

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped<BuffsDisplayStateManager> { (_: Int) ->
            BuffsDisplayStateManagerImpl()
        }
        scoped<BuffsTimerStateManager> { (streamId: String) ->
            BuffsTimerStateManagerImpl(
                displayStateManager = getStreamScope(streamId),
            )
        }
        scoped<BuffsAnswerStateManager> { (streamId: String) ->
            BuffsAnswerStateManagerImpl(
                displayStateManager = getStreamScope(streamId),
                timerStateManager = getStreamScope(streamId),
            )
        }
        scoped { (streamId: String) ->
            AuthViewModel(
                workDispatcher = get(),
                userDataStore = get(),
                authRepository = get(),
                tokenManager = get(),
            )
        }
        scoped { (streamId: String) ->
            LeaderBoardViewModel(
                scoreRepository = getStreamScope(streamId),
                leaderBoardRepository = getStreamScope(streamId),
                buffsRepository = getStreamScope(streamId),
                workDispatcher = get(),
                groupStore = getStreamScope(streamId)
            )
        }

        scoped { (streamId: String) ->
            GroupViewModel(
                buffsRepository = getStreamScope(streamId),
                groupStore = getStreamScope(streamId),
                userDataStore = get(),
                chatRepository = getStreamScope(streamId)
            )
        }

        scoped { (streamId: String) ->
            StreamViewModel(
                configRepository = getStreamScope(streamId),
                clientConfigRepository = get(),
                channelManager = getStreamScope(streamId),
                streamId = streamId,
                themesRepository = get(),
                clientName = get<ClientScope>().account,
                analytics = get(),
                reactionsRepository = getStreamScope(streamId),
                globalChatRepository = getStreamScope(streamId),
                gson = get()
            )
        }

        scoped { (streamId: String) ->
            BuffsViewModel(
                streamScope = getStreamScope(streamId),
                buffsRepository = getStreamScope(streamId),
                scoreRepository = getStreamScope(streamId),
                accountRepository = get(),
                workDispatcher = get(),
                analytics = get(),
                mediaRepository = getStreamScope(streamId),
                onboardingProvider = getStreamScope(streamId),
                answerStateManager = getStreamScope(streamId),
                displayStateManager = getStreamScope(streamId),
                timerStateManager = getStreamScope(streamId),
                screenRepository = getStreamScope(streamId),
                clientConfigRepository = get(),
                userDataStore = get(),
                configRepository = getStreamScope(streamId)
            )
        }

        scoped { (streamId: String) ->
            ScoreViewModel(
                workDispatcher = get(),
                accountRepository = get(),
                scoreRepository = getStreamScope(streamId),
            )
        }

        scoped { (streamId: String) ->
            SettingsViewModel(
                streamId = streamId,
                settingsDataStore = getStreamScope(streamId),
                streamRepository = getStreamScope(streamId),
                mediaRepository = getStreamScope(streamId),
                workDispatcher = get(),
                analytics = get()
            )
        }

        scoped { (streamId: String) ->
            NotificationsViewModel(
                settingsDataStore = getStreamScope(streamId),
                buffsRepository = getStreamScope(streamId),
                workDispatcher = get(),
                analytics = get()
            )
        }
        scoped<ChatSlowModeTimer> { (_: String) ->
            ChatSlowModeTimerImpl()
        }
        scoped { (streamId: String) ->
            GlobalChatViewModel(
                globalChatRepository = getStreamScope(streamId),
                slowModeTimer = getStreamScope(streamId)
            )
        }
    }

    viewModel {
        ScanQRCodeViewModel()
    }
}
