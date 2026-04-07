package com.buffup.sdk.di

import com.buffup.sdk.BuffSdk
import org.koin.core.Koin
import org.koin.core.component.KoinComponent

internal interface BuffKoinComponent : KoinComponent {
    override fun getKoin(): Koin = BuffSdk.koinApp.koin
}
