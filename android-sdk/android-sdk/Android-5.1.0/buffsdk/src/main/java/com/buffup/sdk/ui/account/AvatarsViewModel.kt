package com.buffup.sdk.ui.account

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.common.extensions.unsafeCastIfNotNull
import com.buffup.sdk.data.repositories.assets.AssetsRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.models.assets.Asset
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.*

internal data class AvatarsUiState(
    val avatars: List<Asset>,
    val selectedAvatar: Asset? = null,
    val currentAvatar: Asset? = null
) {
    val confirmButtonIsEnabled: Boolean
        get() {
            return selectedAvatar != null && selectedAvatar != currentAvatar
        }
}

internal class AvatarsViewModel(
    private val application: Application,
    private val workDispatcher: CoroutineDispatcher,
    private val assetsRepository: AssetsRepository,
    private val userDataStore: UserDataStore
) : BaseViewModel() {

    private val _avatarsUiState = MutableLiveData<AvatarsUiState>()
    val avatarsUiState: LiveData<AvatarsUiState> = _avatarsUiState

    init {
        val availableAvatarsDef = viewModelScope.async(workDispatcher) {
            assetsRepository.getAvailableAvatars()
        }
        val currentAvatarUrlDef = viewModelScope.async(workDispatcher) {
            userDataStore.getUserData().account?.avatarURL
        }
        viewModelScope.launch {
            val result = listOf(availableAvatarsDef, currentAvatarUrlDef).awaitAll()
            val availableAvatars: Result<List<Asset>> = result[0].unsafeCastIfNotNull()!!
            val currentAvatar: String = result[1].unsafeCastIfNotNull()!!
            availableAvatars.fold(
                onSuccess = {
                    val avatars = it.toMutableList().apply {
                        add(0, Asset.empty)
                    }
                    val currentAvatar = avatars.find {
                        it.url == currentAvatar
                    } ?: Asset.empty
                    _avatarsUiState.postValue(
                        AvatarsUiState(
                            avatars = avatars,
                            currentAvatar = currentAvatar,
                            selectedAvatar = currentAvatar
                        )
                    )
                },
                onFailure = {
                    _avatarsUiState.postValue(
                        AvatarsUiState(
                            avatars = listOf(Asset.empty)
                        )
                    )
                }
            )
        }
    }

    fun selectAvatar(asset: Asset) {
        _avatarsUiState.postValue(
            _avatarsUiState.value?.copy(
                selectedAvatar = asset
            )
        )
    }

    fun submitAvatar(callback: () -> Unit) {
        _avatarsUiState.value?.selectedAvatar?.let {
            viewModelScope.launch(workDispatcher) {
                assetsRepository.setAvatar(it.url)
                withContext(Dispatchers.Main) {
                    callback.invoke()
                }
            }
        }
    }
}
