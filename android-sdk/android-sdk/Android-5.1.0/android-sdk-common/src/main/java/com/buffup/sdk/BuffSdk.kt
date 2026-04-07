package com.buffup.sdk

import android.content.Context
import androidx.annotation.Keep
import androidx.core.provider.FontRequest
import androidx.emoji.text.EmojiCompat
import androidx.emoji.text.FontRequestEmojiCompatConfig
import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.themes.ThemesRepository
import com.buffup.sdk.di.*
import com.buffup.sdk.facade.BuffFacade
import com.pubnub.components.data.Database
import kotlinx.coroutines.*
import net.danlew.android.joda.JodaTimeAndroid
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.compose.BuildConfig
import org.koin.core.KoinApplication
import org.koin.core.logger.Level
import org.koin.dsl.koinApplication
import timber.log.Timber
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

@Keep
object BuffSdk {

    var isSDKInitialized = false
    private lateinit var clientScope: ClientScope
    internal lateinit var koinApp: KoinApplication
    internal var isDebugModeEnabled = false
        private set
    internal var isAnonymousLoginEnabled = false
    internal var isTvMode = false
    internal var qrCodeTime: Int = 0
    internal var qrCodeFrequency: Int = 0

    var onSignUp: (() -> Unit)? = null

    internal lateinit var internalFacade: BuffFacade

    val ui: UiManager by FacadeDelegateProperty { internalFacade }
    val stream: StreamManager by FacadeDelegateProperty { internalFacade }

    /**
     * Initializes the SDK
     *
     * @param context application context used to start Koin
     * @param clientAccount identifier for client account
     * @param enableDebugMode flag to enable/disable logs and other debugging
     * @param tvMode indicates if sdk is for TV
     * @param qrCodeVisibleDuration indicates how many seconds is QR code visible
     * @param qrCodeVisibleFrequency a value in seconds that specify how frequently the QR Code is shown on the screen
     * options; default value used from BuildConfig
     *
     * @sample initialize(context, "client", false)
     */
    @JvmStatic
    fun initialize(
        context: Context,
        clientAccount: String,
        enableDebugMode: Boolean = BuildConfig.DEBUG,
        anonymousLogin: Boolean = false,
        tvMode: Boolean = false,
        qrCodeVisibleDuration: Int = 0,
        qrCodeVisibleFrequency: Int = 0
    ) = initializeSDK(
        context = context,
        clientAccount = clientAccount,
        enableDebugMode = enableDebugMode,
        anonymousLogin = anonymousLogin,
        tvMode = tvMode,
        qrCodeTime = qrCodeVisibleDuration,
        qrCodeFrequency = qrCodeVisibleFrequency
    )

    /**
     * Signs in to Buff SDK using refresh token
     *
     * @param token refresh token to sign in to the SDK
     *
     * @sample signInUser("token")
     */
    @JvmStatic
    fun signInUser(token: String) {
        runBlocking(Dispatchers.IO) {
            val authRepository = KoinSDKComponent.instance().get<AuthRepository>()
            authRepository.signInWithRefreshToken(token)
        }
    }

    /**
     * Signs in user anonymously
     */
    @JvmStatic
    fun signInUserAnonymously() {
        runBlocking(Dispatchers.IO) {
            val authRepository = KoinSDKComponent.instance().get<AuthRepository>()
            authRepository.clearUserData()
            authRepository.signInAnonymously(true)
            isAnonymousLoginEnabled = true
        }
    }

    internal fun getClientScope() = clientScope

    private fun initializeSDK(
        context: Context,
        enableDebugMode: Boolean,
        clientAccount: String,
        anonymousLogin: Boolean,
        tvMode: Boolean,
        qrCodeTime: Int,
        qrCodeFrequency: Int,
        onComplete: () -> Unit = {},
    ) {
        this.isDebugModeEnabled = enableDebugMode
        this.isAnonymousLoginEnabled = anonymousLogin
        this.isTvMode = tvMode
        this.qrCodeTime = qrCodeTime
        this.qrCodeFrequency = qrCodeFrequency
        initTimber()
        initJodaTime(context)
        initKoin(context, clientAccount)
        Database.initialize(context)
        initEmoji(context)
        onComplete()
        isSDKInitialized = true
        fetchThemes()
        internalFacade = BuffFacade(koinApp.koin.get(), koinApp.koin.get())
    }

    fun deinitializeSDK() {
        if (isSDKInitialized) {
            this.isDebugModeEnabled = BuildConfig.DEBUG
            this.isAnonymousLoginEnabled = isAnonymousLoginEnabled
            this.isTvMode = false
            this.qrCodeTime = 0
            this.qrCodeFrequency = 0
            val job: Job = koinApp.koin.get()
            job.cancel()
            koinApp.close()
            this.isSDKInitialized = false
        }
    }

    private fun initKoin(context: Context, clientAccount: String) {
        clientScope = ClientScope(
            account = clientAccount,
        )
        koinApp = koinApplication {
            if (isDebugModeEnabled) androidLogger(Level.ERROR)
            androidContext(context)
            modules(listOf(commonModule, networkModule, dataModule, viewModelModule, storeModule))
            KoinSDKComponent.setup(koin = koin)
        }
    }

    private fun initEmoji(androidContext: Context) {
        val fontRequest = FontRequest(
            "com.google.android.gms.fonts",
            "com.google.android.gms",
            "Noto Color Emoji Compat",
            R.array.com_google_android_gms_fonts_certs,
        )
        val config = FontRequestEmojiCompatConfig(androidContext, fontRequest)
        config.setReplaceAll(true)
        EmojiCompat.init(config)
    }

    private fun initTimber() {
        if (isDebugModeEnabled) Timber.plant(Timber.DebugTree())
    }

    private fun initJodaTime(context: Context) {
        JodaTimeAndroid.init(context)
    }

    private fun fetchThemes() {
        GlobalScope.launch(Dispatchers.IO) {
            koinApp.koin.get<ThemesRepository>().fetchThemes()
        }
    }

    class FacadeDelegateProperty<T>(private val initializer: () -> T) : ReadOnlyProperty<Any?, T> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): T {
            if (!isSDKInitialized) {
                throw IllegalStateException("BuffSdk is not initialized")
            }
            return initializer()
        }
    }
}
