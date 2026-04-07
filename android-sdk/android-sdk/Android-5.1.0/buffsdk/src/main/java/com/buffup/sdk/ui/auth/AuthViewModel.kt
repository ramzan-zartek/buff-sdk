package com.buffup.sdk.ui.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.buffup.sdk.common.TokenManager
import com.buffup.sdk.data.api.models.auth.isGuest
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.extensions.reason
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

internal class AuthViewModel(
    private val workDispatcher: CoroutineDispatcher,
    private val userDataStore: UserDataStore,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
) : BaseViewModel() {
    private val _signInBannerVisible = mutableStateOf(value = false)
    val signInBannerVisible: State<Boolean> = _signInBannerVisible
    private val _isBuffPassportUser = mutableStateOf(value = false)
    val isBuffPassportUser: State<Boolean> = _isBuffPassportUser
    private val _isUserLoggedIn = mutableStateOf(value = false)
    val isUserLoggedIn: State<Boolean> =   _isUserLoggedIn

    var timerJob: Job? = null

    fun init() {
        viewModelScope.launch { observeUserData() }
    }

    private suspend fun observeUserData() {
        userDataStore.loadUserData().catch { ex ->
            Timber.e(ex)
        }.collect { user ->
            val isGuestUser = user.isGuest()
            _signInBannerVisible.value = isGuestUser
            _isUserLoggedIn.value = isGuestUser.not()
            _isBuffPassportUser.value = !isGuestUser && !tokenManager.passportID.isNullOrBlank()
        }
    }

    fun signInUsingEmail(
        email: String,
        onSuccess: () -> Unit,
        onError: (Throwable) -> Unit,
        onReset: (() -> Unit)? = null
    ) {
        timerJob?.cancel()
        viewModelScope.launch(workDispatcher) {
            val singInResult = authRepository.signInUsingEmail(email = email)

            if (singInResult is CompletableDataResult.Success) {
                withContext(context = Dispatchers.Main) {
                    onSuccess()
                    onReset?.let {
                        runTimer(it)
                    }
                }
            } else if (singInResult is CompletableDataResult.Failure) {
                Timber.e(singInResult.reason)
                withContext(context = Dispatchers.Main) {
                    onError(singInResult.error)
                }
            }
        }
    }

    private fun runTimer(onReset: () -> Unit) {
        timerJob = viewModelScope.launch(workDispatcher) {
            delay(5000L)
            withContext(Dispatchers.Main) {
                onReset()
            }
        }
    }

    fun verifyEmailOTP(
        email: String,
        oneTimePassword: String,
        onSuccess: () -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        timerJob?.cancel()
        viewModelScope.launch(workDispatcher) {
            val singInResult = authRepository.verifyEmailOTP(
                email = email,
                oneTimePassword = oneTimePassword,
            )

            if (singInResult is CompletableDataResult.Success) {
                withContext(context = Dispatchers.Main) {
                    _signInBannerVisible.value = false
                    onSuccess()
                }
            } else if (singInResult is CompletableDataResult.Failure) {
                Timber.e(singInResult.reason)
                withContext(context = Dispatchers.Main) {
                    onError(singInResult.error)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
