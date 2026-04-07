package com.buffup.sdk

import org.junit.After
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest

internal interface BaseTest : KoinTest {
    @After
    fun after() {
        stopKoin()
    }
}
