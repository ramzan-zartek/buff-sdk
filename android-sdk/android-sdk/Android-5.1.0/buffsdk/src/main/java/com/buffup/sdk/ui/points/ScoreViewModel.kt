package com.buffup.sdk.ui.points

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import com.buffup.sdk.data.api.models.auth.AuthUser
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.score.ScoreRepository
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch

internal class ScoreViewModel(
    private val workDispatcher: CoroutineDispatcher,
    private val accountRepository: AccountRepository,
    scoreRepository: ScoreRepository,
) : BaseViewModel() {
    private val user: LiveData<AuthUser> = accountRepository.getUser().asLiveData()
    val userAccount: LiveData<AuthUserAccount?> = user.map { user -> user.account }
    val points: LiveData<Int> = scoreRepository.getPoints().asLiveData()

    init {
        getAccount()
    }

    fun getAccount() = viewModelScope.launch(workDispatcher) {
        accountRepository.requestAccount()
    }
}
