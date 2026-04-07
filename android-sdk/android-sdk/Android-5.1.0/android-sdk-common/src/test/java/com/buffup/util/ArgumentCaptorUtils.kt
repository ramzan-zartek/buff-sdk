package com.buffup.util

import org.mockito.ArgumentCaptor

internal inline fun <reified T : Any> argumentCaptor() = ArgumentCaptor.forClass(T::class.java)
