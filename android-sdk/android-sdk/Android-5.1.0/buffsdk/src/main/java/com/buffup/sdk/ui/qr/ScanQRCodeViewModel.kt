package com.buffup.sdk.ui.qr

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.*
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.QrUtils
import com.buffup.sdk.common.QrUtils.getQueryParameterIgnoreCase
import com.buffup.sdk.data.repositories.screen.ScreenRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class ScanQRCodeViewModel : ViewModel() {

    private val _openSettingsLiveData = MutableLiveData<Unit>()
    val openSettingsLiveData: LiveData<Unit>
        get() = _openSettingsLiveData

    private val _invalidQrErrorLiveData = MutableLiveData<Unit>()
    val invalidQrErrorLiveData: LiveData<Unit>
        get() = _invalidQrErrorLiveData

    private val _navigateToSecondScreenApp = MutableLiveData<String>()
    val navigateToSecondScreenApp: LiveData<String>
        get() = _navigateToSecondScreenApp

    fun onOpenSettingsButtonClicked() {
        _openSettingsLiveData.postValue(Unit)
    }

    fun handleQrContent(context: Context, qrContent: String) {
        try {
            val uri = qrContent.toUri()
            uri.getQueryParameterIgnoreCase(QrUtils.SCREEN_ID)?.let {
                if (checkIfClientMatchesAndInitializeSdkIfNeeded(uri, context)) {
                    checkScreenId(it, qrContent)
                } else {
                    _invalidQrErrorLiveData.postValue(Unit)
                }
            } ?: run {
                checkForStreamIdOrProviderId(uri, qrContent, context)
            }
        } catch (ignored: Exception) {
            _invalidQrErrorLiveData.postValue(Unit)
        }
    }

    private fun checkForStreamIdOrProviderId(uri: Uri, qrContent: String, context: Context) {
        val streamId = uri.getQueryParameterIgnoreCase(QrUtils.STREAM_ID)
        val providerId = uri.getQueryParameterIgnoreCase(QrUtils.PROVIDER_ID)
        if ((streamId != null || providerId != null)
            && checkIfClientMatchesAndInitializeSdkIfNeeded(uri, context)
        ) {
            _navigateToSecondScreenApp.postValue(qrContent)
        } else {
            _invalidQrErrorLiveData.postValue(Unit)
        }
    }

    private fun checkScreenId(screenId: String, qrContent: String) {
        viewModelScope.launch {
            val screenRepository: ScreenRepository = BuffSdk.koinApp.koin.get()
            val result = withContext(Dispatchers.IO) {
                screenRepository.getScreenDataByScreenId(screenId)
            }
            result.getOrNull()?.let {
                _navigateToSecondScreenApp.postValue(qrContent)
            } ?: _invalidQrErrorLiveData.postValue(Unit)
        }
        _navigateToSecondScreenApp.postValue(qrContent)

    }

    private fun checkIfClientMatchesAndInitializeSdkIfNeeded(uri: Uri, context: Context): Boolean {
        val clientName = uri.getQueryParameterIgnoreCase(QrUtils.CLIENT_NAME) ?: return false
        return if (!BuffSdk.isSDKInitialized) {
            if (!context.isInternalApp()) {
                false
            } else {
                BuffSdk.initialize(
                    context,
                    clientName
                )
                true
            }
        } else {
            clientName.lowercase() == BuffSdk.getClientScope().account.lowercase()
        }
    }

    private fun Context.isInternalApp(): Boolean {
        val whitelist = listOf(
            SECOND_SCREEN_APP_PACKAGE_NAME,
            RED_APP_DEV,
            RED_APP_STAGING,
            RED_APP
        )
        return whitelist.contains(packageName)
    }

    companion object {
        private const val SECOND_SCREEN_APP_PACKAGE_NAME = "com.sportbuff.sportbuff"
        private const val RED_APP_DEV = "com.buffup.app.dev"
        private const val RED_APP_STAGING = "com.buffup.app.staging"
        private const val RED_APP = "com.buffup.app"
    }
}
