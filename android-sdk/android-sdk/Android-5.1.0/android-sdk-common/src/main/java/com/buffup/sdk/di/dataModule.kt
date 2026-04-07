package com.buffup.sdk.di

import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.getStreamScope
import com.buffup.sdk.data.managers.PubnubChatManager
import com.buffup.sdk.data.managers.PubnubChatManagerImpl
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.account.AccountRepositoryImpl
import com.buffup.sdk.data.repositories.assets.AssetsRepository
import com.buffup.sdk.data.repositories.assets.AssetsRepositoryImpl
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.auth.AuthRepositoryImpl
import com.buffup.sdk.data.repositories.buffs.BuffsRepository
import com.buffup.sdk.data.repositories.buffs.BuffsRepositoryImpl
import com.buffup.sdk.data.repositories.chat.ChatRepository
import com.buffup.sdk.data.repositories.chat.ChatRepositoryImpl
import com.buffup.sdk.data.repositories.clientconfig.ClientConfigRepository
import com.buffup.sdk.data.repositories.clientconfig.ClientConfigRepositoryImpl
import com.buffup.sdk.data.repositories.config.ConfigRepository
import com.buffup.sdk.data.repositories.config.ConfigRepositoryImpl
import com.buffup.sdk.data.repositories.globalchat.GlobalChatRepository
import com.buffup.sdk.data.repositories.globalchat.GlobalChatRepositoryImpl
import com.buffup.sdk.data.repositories.group.GroupRepository
import com.buffup.sdk.data.repositories.group.GroupRepositoryImp
import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepository
import com.buffup.sdk.data.repositories.leaderboard.LeaderBoardRepositoryImpl
import com.buffup.sdk.data.repositories.media.MediaRepository
import com.buffup.sdk.data.repositories.media.MediaRepositoryImpl
import com.buffup.sdk.data.repositories.reactions.ReactionsRepository
import com.buffup.sdk.data.repositories.reactions.ReactionsRepositoryImpl
import com.buffup.sdk.data.repositories.resources.ResourcesRepository
import com.buffup.sdk.data.repositories.resources.ResourcesRepositoryImpl
import com.buffup.sdk.data.repositories.score.ScoreRepository
import com.buffup.sdk.data.repositories.score.ScoreRepositoryImpl
import com.buffup.sdk.data.repositories.screen.ScreenRepository
import com.buffup.sdk.data.repositories.screen.ScreenRepositoryImpl
import com.buffup.sdk.data.repositories.stream.StreamProvider
import com.buffup.sdk.data.repositories.stream.StreamRepository
import com.buffup.sdk.data.repositories.stream.StreamRepositoryImpl
import com.buffup.sdk.data.repositories.themes.ThemesRepository
import com.buffup.sdk.data.repositories.themes.ThemesRepositoryImpl
import org.koin.core.qualifier.named
import org.koin.core.qualifier.qualifier
import org.koin.dsl.module

internal val dataModule = module {

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped<ConfigRepository> { (streamId: String) ->
            ConfigRepositoryImpl(
                configService = get(),
                configDataStore = getStreamScope(streamId),
                userConfigDataStore = get(),
                streamId = streamId,
            )
        }
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authService = get(),
            tokenService = get(qualifier = qualifier(Constants.Koin.TOKEN_SERVICE)),
            tokenManager = get(),
            userDataStore = get(),
            accountRepository = get(),
            analytics = get(),
        )
    }

    single<AccountRepository> {
        AccountRepositoryImpl(
            accountService = get(),
            userDataStore = get(),
            gson = get()
        )
    }

    single<AssetsRepository> {
        AssetsRepositoryImpl(
            assetsService = get(),
            accountService = get(),
            accountRepository = get(),
            userDataStore = get()
        )
    }

    single<StreamRepository> {
        StreamRepositoryImpl(
            streamService = get()
        )
    }

    single {
        StreamProvider(
            streamRepository = get(),
            workDispatcher = get()
        )
    }

    single<ScreenRepository> {
        ScreenRepositoryImpl(
            screenService = get(),
            deviceConfigProvider = get()
        )
    }

    single<ClientConfigRepository> {
        ClientConfigRepositoryImpl(
            clientService = get(),
            clientConfigDataStore = get()
        )
    }

    single<ThemesRepository> {
        ThemesRepositoryImpl(
            themeService = get(),
            themesDataStore = get(),
            clientName = get<ClientScope>().account
        )
    }

    single<ResourcesRepository> {
        ResourcesRepositoryImpl(
            stringsService = get(),
            resourcesDataStore = get(),
            stringResHelperWriter = get()
        )
    }

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped<BuffsRepository> { (streamId: String) ->
            BuffsRepositoryImpl(
                socketChannelManager = getStreamScope(streamId),
                gson = get(),
                workDispatcher = get(),
                defaultPreferredLanguage = get(named(Constants.Koin.LANGUAGE_TAG)),
                buffService = get(),
                streamId = streamId,
                gameId = get<StreamScope>().gameId,
                analytics = get(),
                accountRepository = get(),
                settingsDataStore = getStreamScope(streamId),
                configDataStore = getStreamScope(streamId),
                tvBuffsDataStore = getStreamScope(streamId),
                screenRepository = getStreamScope(streamId),
                clientName = get<ClientScope>().account
            )
        }

        scoped<ScoreRepository> { (_: String) ->
            ScoreRepositoryImpl()
        }

        scoped<LeaderBoardRepository> { (streamId: String) ->
            LeaderBoardRepositoryImpl(
                leaderBoardService = get(),
                accountRepository = get(),
                settingsDataStore = get(),
                streamId = streamId,
                gson = get(),
                channelManager = get(),
                clientName = get<ClientScope>().account,
                job = getStreamScope(streamId)
            )
        }

        scoped<GroupRepository> { (streamId: String) ->
            GroupRepositoryImp(
                groupService = get(),
                gson = get(),
                leaderBoardRepository = getStreamScope(streamId)
            )
        }

        scoped<MediaRepository> { (streamId: String) ->
            MediaRepositoryImpl(
                mediaManager = get(),
                mediaDataStore = getStreamScope(streamId),
                settingsDataStore = getStreamScope(streamId),
                mediaProvider = getStreamScope(streamId),
            )
        }

        scoped<ChatRepository> { (streamId: String) ->
            ChatRepositoryImpl(
                groupStore = getStreamScope(streamId),
                gson = get(),
                analytics = get(),
                groupService = get()
            )
        }

        scoped<ReactionsRepository> { (streamId: String) ->
            ReactionsRepositoryImpl(
                streamId = streamId,
                reactionsService = get(),
                reactionsDataStore = getStreamScope(streamId),
                channelManager = getStreamScope(streamId),
                clientName = get<ClientScope>().account,
                gson = get(),
                job = getStreamScope(streamId),
                context = get(),
                analytics = get()
            )
        }

        scoped<GlobalChatRepository> { (streamId: String) ->
            GlobalChatRepositoryImpl(
                streamId = streamId,
                clientName = get<ClientScope>().account,
                globalChatService = get(),
                pubnubChatManager = getStreamScope(streamId),
                accountRepository = get(),
                globalChatDataStore = get(),
                userDataStore = get(),
                channelManager = getStreamScope(streamId),
                job = getStreamScope(streamId)
            )
        }

        scoped<PubnubChatManager> { (_: String) ->
            PubnubChatManagerImpl(gson = get())
        }
    }
}
