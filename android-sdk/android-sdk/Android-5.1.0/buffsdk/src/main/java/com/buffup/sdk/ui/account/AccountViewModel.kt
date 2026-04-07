package com.buffup.sdk.ui.account

import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.extensions.reason
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

internal class AccountViewModel(
    private val workDispatcher: CoroutineDispatcher,
    private val userDataStore: UserDataStore,
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel() {
    val authUserAccount = accountRepository.getUser().map { user -> user.account }

    fun requestAccount(force: Boolean = false) = viewModelScope.launch {
        accountRepository.requestAccount(force)
    }

    fun signOut(callback: () -> Unit) {
        viewModelScope.launch(workDispatcher) {
            userDataStore.clearUserData()
            withContext(Dispatchers.Main) {
                callback()
            }
        }
    }

    fun updateDisplayName(
        displayName: String,
        onSuccess: (() -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {
        viewModelScope.launch(workDispatcher) {
            val result = accountRepository.updateDisplayName(displayName = displayName)

            if (result is CompletableDataResult.Success) {
                withContext(context = Dispatchers.Main) {
                    onSuccess?.invoke()
                }
            } else if (result is CompletableDataResult.Failure) {
                Timber.e(result.reason)
                withContext(context = Dispatchers.Main) {
                    onError?.invoke(result.error)
                }
            }
        }
    }

    fun requestOneTimePassword(
        email: String,
        onSuccess: () -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        viewModelScope.launch(workDispatcher) {
            val singInResult = authRepository.signInUsingEmail(email = email)

            if (singInResult is CompletableDataResult.Success) {
                withContext(context = Dispatchers.Main) {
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

    fun updateEmail(
        email: String,
        oneTimePassword: String,
        onSuccess: () -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        viewModelScope.launch(workDispatcher) {
            val result = accountRepository.updateEmail(
                email = email,
                oneTimePassword = oneTimePassword,
            )

            if (result is CompletableDataResult.Success) {
                withContext(context = Dispatchers.Main) {
                    onSuccess()
                }
            } else if (result is CompletableDataResult.Failure) {
                Timber.e(result.reason)
                withContext(context = Dispatchers.Main) {
                    onError(result.error)
                }
            }
        }
    }
}
