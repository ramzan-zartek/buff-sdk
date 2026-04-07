package com.buffup.sdk.ui.base

import androidx.annotation.CallSuper
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import timber.log.Timber

internal abstract class BaseViewModel : ViewModel() {

    private val parentJob = SupervisorJob()
    private val coroutineExceptionHandler: CoroutineExceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            Timber.e(throwable.message.toString())
        }
    protected val viewModelScope =
        CoroutineScope(Dispatchers.Main + parentJob + coroutineExceptionHandler)

    override fun onCleared() {
        super.onCleared()
        parentJob.cancel()
    }

    @CallSuper
    open fun release() {
        onCleared()
    }
}
