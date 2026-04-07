@file:SuppressWarnings("MaximumLineLength", "MaxLineLength")

package com.buffup.sdk.di

import android.content.Context
import com.amplitude.api.Amplitude
import com.amplitude.api.Identify
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.BuildConfig
import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.common.ChannelFactory
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.Constants.Koin.AUTH_API_RETROFIT
import com.buffup.sdk.common.Constants.Koin.AUTH_RETROFIT
import com.buffup.sdk.common.Constants.Koin.CONFIG_API_RETROFIT
import com.buffup.sdk.common.Constants.Koin.LIVE_API_RETROFIT
import com.buffup.sdk.common.Constants.Koin.LIVE_PROD_API_RETROFIT
import com.buffup.sdk.common.Constants.Koin.RESOURCES_API_RETROFIT
import com.buffup.sdk.common.Constants.Koin.TOKEN_SERVICE
import com.buffup.sdk.common.Constants.Koin.WEB_API_RETROFIT
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.mediator.createDeserializer
import com.buffup.sdk.data.api.deserializers.DateTimeDeserializer
import com.buffup.sdk.data.api.deserializers.PubNubMessageDeserializer
import com.buffup.sdk.data.api.interceptors.HeadersInterceptor
import com.buffup.sdk.data.api.interceptors.RefreshTokenInterceptor
import com.buffup.sdk.data.api.models.leaderboard.StandingMethod
import com.buffup.sdk.data.api.models.leaderboard.StandingMethodTypeAdapter
import com.buffup.sdk.data.api.models.socket.SocketEvent
import com.buffup.sdk.data.api.models.socket.SocketEventAdapter
import com.buffup.sdk.data.api.models.socket.SocketMessage
import com.buffup.sdk.data.api.models.voteable.AnswerInterface
import com.buffup.sdk.data.api.models.voteable.AnswerInterfaceAdapter
import com.buffup.sdk.data.api.models.voteable.Layout
import com.buffup.sdk.data.api.models.voteable.LayoutAdapter
import com.buffup.sdk.data.api.models.voteable.Lifecycle
import com.buffup.sdk.data.api.models.voteable.LifecycleAdapter
import com.buffup.sdk.data.api.models.voteable.VoteState
import com.buffup.sdk.data.api.models.voteable.VoteStateAdapter
import com.buffup.sdk.data.api.services.AccountService
import com.buffup.sdk.data.api.services.AssetsService
import com.buffup.sdk.data.api.services.AuthService
import com.buffup.sdk.data.api.services.BuffService
import com.buffup.sdk.data.api.services.ClientConfigService
import com.buffup.sdk.data.api.services.ConfigService
import com.buffup.sdk.data.api.services.GlobalChatService
import com.buffup.sdk.data.api.services.GroupService
import com.buffup.sdk.data.api.services.HeartbeatService
import com.buffup.sdk.data.api.services.LeaderBoardService
import com.buffup.sdk.data.api.services.ReactionsService
import com.buffup.sdk.data.api.services.ScreenService
import com.buffup.sdk.data.api.services.StreamService
import com.buffup.sdk.data.api.services.StringsService
import com.buffup.sdk.data.api.services.ThemeService
import com.buffup.sdk.data.api.services.TokenService
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.data.api.socket.SocketChannelManager
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.HorizontalAlignmentAdapter
import com.buffup.sdk.models.VerticalAlignment
import com.buffup.sdk.models.VerticalAlignmentAdapter
import com.buffup.sdk.ui.config.onboarding.OnboardingService
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.GsonBuilder
import io.github.centrifugal.centrifuge.Client
import io.github.centrifugal.centrifuge.ConnectedEvent
import io.github.centrifugal.centrifuge.ConnectingEvent
import io.github.centrifugal.centrifuge.DisconnectedEvent
import io.github.centrifugal.centrifuge.ErrorEvent
import io.github.centrifugal.centrifuge.EventListener
import io.github.centrifugal.centrifuge.MessageEvent
import io.github.centrifugal.centrifuge.Options
import io.github.centrifugal.centrifuge.ServerJoinEvent
import io.github.centrifugal.centrifuge.ServerLeaveEvent
import io.github.centrifugal.centrifuge.ServerPublicationEvent
import io.github.centrifugal.centrifuge.ServerSubscribedEvent
import io.github.centrifugal.centrifuge.ServerSubscribingEvent
import io.github.centrifugal.centrifuge.ServerUnsubscribedEvent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.joda.time.DateTime
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.converter.simplexml.SimpleXmlConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit

internal val networkModule = module {

    single { DateTimeDeserializer() }

    single {
        PubNubMessageDeserializer(
            pubNubEventDeserializer = get(),
        )
    }

    single { AnswerInterfaceAdapter() }
    single { LifecycleAdapter() }
    single { LayoutAdapter() }
    single { HorizontalAlignmentAdapter() }
    single { VerticalAlignmentAdapter() }
    single { SocketEventAdapter() }
    single { VoteStateAdapter() }
    single { StandingMethodTypeAdapter() }

    single {
        GsonBuilder()
            .registerTypeAdapter(DateTime::class.java, get<DateTimeDeserializer>())
            .registerTypeAdapter(SocketMessage::class.java, get<PubNubMessageDeserializer>())
            .registerTypeAdapter(
                AnswerInterface::class.java,
                get<AnswerInterfaceAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                Lifecycle::class.java,
                get<LifecycleAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                Layout::class.java,
                get<LayoutAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                HorizontalAlignment::class.java,
                get<HorizontalAlignmentAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                VerticalAlignment::class.java,
                get<VerticalAlignmentAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                SocketEvent::class.java,
                get<SocketEventAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                VoteState::class.java,
                get<VoteStateAdapter>().createDeserializer()
            )
            .registerTypeAdapter(
                StandingMethod::class.java,
                get<StandingMethodTypeAdapter>().createDeserializer()
            )
            .create()
    }

    single {
        HttpLoggingInterceptor(HttpLoggingInterceptor.Logger.DEFAULT).apply {
            level = if (BuffSdk.isDebugModeEnabled) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
    }

    single { HeadersInterceptor() }

    single { RefreshTokenInterceptor() }

    single(named(Constants.Koin.API_BASE_URL)) {
        BuildConfig.LIVE_API_URL
    }

    single(named(Constants.Koin.API_BASE_CONFIG_URL)) {
        BuildConfig.CLIENT_CONFIG_URL
    }

    single(named(Constants.Koin.API_LIVE_URL)) {
        BuildConfig.LIVE_API_URL
    }

    single(named(Constants.Koin.API_AUTH_URL)) {
        BuildConfig.AUTH_API_URL
    }

    single(named(Constants.Koin.API_RESOURCES_URL)) {
        BuildConfig.BASE_RESOURCES_URL_FORMAT
    }

    single(named(Constants.Koin.API_BASE_AUTH_URL)) {
        BuildConfig.AUTH_API_URL
    }

    single(named(Constants.Koin.WEB_SOCKET_URL)) {
        BuildConfig.BASE_WEB_SOCKET_FORMAT.format(Locale.ENGLISH, get<ClientScope>().account)
    }

    single(named(Constants.Koin.API_PROD_LIVE_URL)) {
        BuildConfig.LIVE_PROD_API_URL
    }

    single {
        OkHttpClient.Builder().apply {
            addInterceptor(get<RefreshTokenInterceptor>())
            addInterceptor(get<HeadersInterceptor>())
            addInterceptor(get<HttpLoggingInterceptor>())
            cache(get())
            readTimeout(10L, TimeUnit.SECONDS)
            connectTimeout(10L, TimeUnit.SECONDS)
        }.build()
    }

    single {
        val cacheSize = 20 * 1024 * 1024L
        Cache(get<Context>().cacheDir, cacheSize)
    }

    single<Retrofit>(named(WEB_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_BASE_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(CONFIG_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_BASE_CONFIG_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(LIVE_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_LIVE_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(RESOURCES_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(SimpleXmlConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_RESOURCES_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(AUTH_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_AUTH_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(AUTH_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_BASE_AUTH_URL)))
            .client(get())
            .build()
    }

    single<Retrofit>(named(LIVE_PROD_API_RETROFIT)) {
        Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_PROD_LIVE_URL)))
            .client(get())
            .build()
    }

    single {
        ChannelFactory()
    }

    single {
        val listener: EventListener = object : EventListener() {
            override fun onConnected(client: Client?, event: ConnectedEvent?) {
                BuffLogger.log("Centrifugo onConnected")
            }

            override fun onDisconnected(client: Client?, event: DisconnectedEvent) {
                BuffLogger.log("Centrifugo onDisconnected / " + event.reason)
                val identify = Identify().add(Analytics.CENTRIFUGO_DISCONNECTEZD, 1)
                Amplitude.getInstance().identify(identify)
                if (event.reason == "bad request") {
                    client?.connect()
                }
            }

            override fun onConnecting(client: Client?, event: ConnectingEvent?) {
                super.onConnecting(client, event)
                BuffLogger.log("Centrifugo onConnecting")
            }

            override fun onError(client: Client?, event: ErrorEvent?) {
                super.onError(client, event)
                BuffLogger.log("Centrifugo onError ${event?.error}")
            }

            override fun onMessage(client: Client?, event: MessageEvent?) {
                super.onMessage(client, event)
                BuffLogger.log("Centrifugo onMessage")
            }

            override fun onSubscribed(client: Client?, event: ServerSubscribedEvent?) {
                super.onSubscribed(client, event)
                BuffLogger.log("Centrifugo onSubscribed")
            }

            override fun onSubscribing(client: Client?, event: ServerSubscribingEvent?) {
                super.onSubscribing(client, event)
                BuffLogger.log("Centrifugo onSubscribing")
            }

            override fun onUnsubscribed(client: Client?, event: ServerUnsubscribedEvent?) {
                super.onUnsubscribed(client, event)
                BuffLogger.log("Centrifugo onUnsubscribed")
            }

            override fun onPublication(client: Client?, event: ServerPublicationEvent?) {
                super.onPublication(client, event)
                BuffLogger.log("Centrifugo onPublication")
            }

            override fun onJoin(client: Client?, event: ServerJoinEvent?) {
                super.onJoin(client, event)
                BuffLogger.log("Centrifugo onJoin")
            }

            override fun onLeave(client: Client?, event: ServerLeaveEvent?) {
                super.onLeave(client, event)
                BuffLogger.log("Centrifugo onLeave")
            }
        }

        Client(
            get(named(Constants.Koin.WEB_SOCKET_URL)),
            Options(), listener
        ).apply {
            connect()
        }
    }

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped<ChannelManager> { (streamId: String) ->
            SocketChannelManager(
                client = get(),
                defaultChannels = get<ChannelFactory>().getChannels(
                    gameId = get<StreamScope>().gameId,
                    clientName = get<ClientScope>().account
                )
            )
        }
    }

    single(named(TOKEN_SERVICE)) {
        Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create(get()))
            .baseUrl(get<String>(named(Constants.Koin.API_BASE_URL)))
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(get<HeadersInterceptor>())
//                    .addInterceptor(get<HttpLoggingInterceptor>())
                    .build()
            )
            .build()
            .create(TokenService::class.java)
    }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(AccountService::class.java) }

    single { get<Retrofit>(named(AUTH_RETROFIT)).create(AuthService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(BuffService::class.java) }

    single { get<Retrofit>(named(LIVE_PROD_API_RETROFIT)).create(LeaderBoardService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(GroupService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(StreamService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(ScreenService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(ConfigService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(OnboardingService::class.java) }

    single { get<Retrofit>(named(WEB_API_RETROFIT)).create(AssetsService::class.java) }

    single { get<Retrofit>(named(RESOURCES_API_RETROFIT)).create(ThemeService::class.java) }

    single { get<Retrofit>(named(RESOURCES_API_RETROFIT)).create(StringsService::class.java) }

    single { get<Retrofit>(named(CONFIG_API_RETROFIT)).create(ClientConfigService::class.java) }

    single { get<Retrofit>(named(LIVE_API_RETROFIT)).create(ReactionsService::class.java) }

    single { get<Retrofit>(named(LIVE_API_RETROFIT)).create(GlobalChatService::class.java) }

    single { get<Retrofit>(named(AUTH_API_RETROFIT)).create(HeartbeatService::class.java) }
}
