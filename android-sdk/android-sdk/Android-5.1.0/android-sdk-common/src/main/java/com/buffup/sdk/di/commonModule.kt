package com.buffup.sdk.di

import android.annotation.SuppressLint
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.JWTTokenManager
import com.buffup.sdk.common.TokenManager
import com.buffup.sdk.common.analytics.AmplitudeAnalytics
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.AnalyticsImp
import com.buffup.sdk.common.extensions.getStreamScope
import com.buffup.sdk.common.heartbeat.HeartbeatWorker
import com.buffup.sdk.common.heartbeat.HeartbeatWorkerImpl
import com.buffup.sdk.common.resources.StringResHelper
import com.buffup.sdk.common.resources.StringResHelperImpl
import com.buffup.sdk.common.resources.StringResHelperWriter
import com.buffup.sdk.common.stream.StreamQrParser
import com.buffup.sdk.common.stream.StreamQrParserImpl
import com.buffup.sdk.common.stream.StreamRepository
import com.buffup.sdk.common.stream.StreamRepositoryImpl
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.data.repositories.auth.UserPreferencesDataStore
import com.buffup.sdk.data.repositories.buffs.TvBuffsDataStore
import com.buffup.sdk.data.repositories.buffs.TvBuffsDataStoreImpl
import com.buffup.sdk.data.repositories.config.*
import com.buffup.sdk.data.repositories.globalchat.GlobalChatDataStore
import com.buffup.sdk.data.repositories.globalchat.GlobalChatPreferencesDataStore
import com.buffup.sdk.data.repositories.media.MediaDataStore
import com.buffup.sdk.data.repositories.media.MediaDataStoreImp
import com.buffup.sdk.data.repositories.media.MediaManager
import com.buffup.sdk.data.repositories.reactions.ReactionsDataStore
import com.buffup.sdk.data.repositories.reactions.ReactionsDataStoreImpl
import com.buffup.sdk.data.repositories.resources.ResourcesDataStore
import com.buffup.sdk.data.repositories.resources.ResourcesDataStoreImpl
import com.buffup.sdk.data.repositories.stream.SettingsDataStore
import com.buffup.sdk.data.repositories.stream.SettingsPreferencesDataStore
import com.buffup.sdk.data.repositories.themes.ThemesDataStore
import com.buffup.sdk.data.repositories.themes.ThemesDataStoreImpl
import com.buffup.sdk.ui.accountedit.FileFactory
import com.buffup.sdk.ui.config.deviceconfig.DeviceConfigProvider
import com.buffup.sdk.ui.config.deviceconfig.DeviceConfigProviderImpl
import com.buffup.sdk.ui.config.media.MediaProvider
import com.buffup.sdk.ui.config.media.MediaProviderImp
import com.buffup.sdk.ui.config.onboarding.OnboardingProvider
import com.buffup.sdk.ui.config.onboarding.OnboardingProviderImp
import com.buffup.sdk.ui.static.StaticResourcesRepository
import com.buffup.sdk.ui.static.StaticResourcesRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose
import org.simpleframework.xml.core.Persister

@SuppressLint("ConstantLocale")
internal val commonModule = module {

    factory(named(Constants.Koin.LANGUAGE_TAG)) {
        if (BuffSdk.isDebugModeEnabled) Constants.Language.Fallback
        else Constants.Language.Fallback
    }

    single { Dispatchers.IO }

    single { FileFactory() }

    single {
        MediaManager(
            context = get()
        )
    }

    single<TokenManager> { JWTTokenManager() }

    single<Analytics> {
        AnalyticsImp(
            analyticsProvider = listOf(
                AmplitudeAnalytics(
                    application = get()
                )
            )
        )
    }

    single<UserDataStore> {
        UserPreferencesDataStore(
            context = get(),
            gson = get(),
            analytics = get(),
            supervisorJob = get()
        )
    }

    single { BuffSdk.getClientScope() }

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped { (streamScope: StreamScope) -> streamScope }
    }

    single<MediaDataStore> {
        MediaDataStoreImp(
            context = get()
        )
    }

    single<DeviceConfigProvider> {
        DeviceConfigProviderImpl(context = get())
    }

    single<StaticResourcesRepository> { StaticResourcesRepositoryImpl() }

    single<ClientConfigDataStore> {
        ClientConfigPreferencesDataStore(
            context = get(),
            gson = get(),
            clientName = get<ClientScope>().account,
            supervisorJob = get()
        )
    }

    single<UserConfigDataStore> {
        UserConfigDataStorePreferencesDataStore(
            context = get(),
            gson = get(),
            supervisorJob = get()
        )
    }

    single<ThemesDataStore> {
        ThemesDataStoreImpl(
            context = get(),
            gson = get(),
            supervisorJob = get(),
            clientName = get<ClientScope>().account
        )
    }

    single<ResourcesDataStore> {
        ResourcesDataStoreImpl(
            context = get(),
            serializer = Persister(),
            supervisorJob = get(),
            clientName = get<ClientScope>().account
        )
    }

    single<GlobalChatDataStore> {
        GlobalChatPreferencesDataStore(
            gson = get(),
            context = get(),
            supervisorJob = get()
        )
    }

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped<SettingsDataStore> { (streamId: String) ->
            SettingsPreferencesDataStore(
                context = get(),
                gson = get(),
                streamId = streamId,
                supervisorJob = getStreamScope(streamId)
            )
        }

        scoped<TvBuffsDataStore> { (_: String) ->
            TvBuffsDataStoreImpl()
        }

        scoped<ConfigDataStore> { (streamId: String) ->
            ConfigPreferencesDataStore(
                context = get(),
                gson = get(),
                mediaDataStore = getStreamScope(streamId),
                streamId = streamId,
                supervisorJob = getStreamScope(streamId)
            )
        }

        scoped<OnboardingProvider> { (streamId: String) ->
            OnboardingProviderImp(
                onboardingService = getStreamScope(streamId),
                configDataStore = getStreamScope(streamId),
            )
        }

        scoped<MediaProvider> { (streamId: String) ->
            MediaProviderImp(
                configDataStore = getStreamScope(streamId),
            )
        }

        scoped<ReactionsDataStore> { (_: String) ->
            ReactionsDataStoreImpl()
        }

        scoped<Job> {
            SupervisorJob()
        }.onClose {
            it?.cancel()
        }
    }

    single<Job> { SupervisorJob() }

    single { StringResHelperImpl(get()) }
    single<StringResHelperWriter> { get<StringResHelperImpl>() }
    single<StringResHelper> { get<StringResHelperImpl>() }

    single<StreamQrParser> {
        StreamQrParserImpl()
    }

    single<HeartbeatWorker> {
        HeartbeatWorkerImpl(
            heartbeatService = get(),
            deviceConfigProvider = get(),
            userDataStore = get()
        )
    }

    single<StreamRepository> {
        StreamRepositoryImpl(
            streamProvider = get(),
            authRepository = get(),
            screenRepository = get(),
            sdkSupervisorJob = get(),
            analytics = get(),
            socketClient = get(),
            clientName = get<ClientScope>().account,
            gson = get(),
            streamQrParser = get(),
            heartbeatWorker = get()
        )
    }
}
