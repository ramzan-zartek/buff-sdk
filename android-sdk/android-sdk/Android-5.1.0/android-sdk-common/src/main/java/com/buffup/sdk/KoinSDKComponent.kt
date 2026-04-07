package com.buffup.sdk

import com.buffup.sdk.data.repositories.stream.StreamProvider
import org.koin.core.Koin

class KoinSDKComponent(internal val koin: Koin) {
    internal inline fun <reified T : Any> get(): T = koin.get()
    internal inline fun <reified T : Any> inject(): Lazy<T> = koin.inject()

    fun streamProvider(): Lazy<StreamProvider> = inject()

    fun getStreamProvider(): StreamProvider = get()

    companion object {
        private var component: KoinSDKComponent? = null
        internal fun setup(koin: Koin) {
            component = KoinSDKComponent(koin = koin)
        }

        fun instance(): KoinSDKComponent {
            return component ?: throw RuntimeException(
                "Cannot access KoinSDKComponent before SDK initialization"
            )
        }

        fun instanceOrNull(): KoinSDKComponent? = component
    }
}
