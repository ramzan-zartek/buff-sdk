package com.buffup.app.ui.splashactivity

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.app.model.SignInResult
import com.buffup.app.ui.base.BaseViewModel
import kotlinx.coroutines.launch

class SplashViewModel : BaseViewModel() {
    private val _signInResult = MutableLiveData<SignInResult>()
    val signInResult: LiveData<SignInResult> = _signInResult

    fun signInAsGuest(remote: Boolean = false) =
        viewModelScope.launch {
            try {
                _signInResult.value = SignInResult.Loading
                _signInResult.value = if (remote) SignInResult.Remote else SignInResult.Success
            } catch (error: Throwable) {
                _signInResult.value = SignInResult.Error(error)
            }
        }
}
