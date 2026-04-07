package com.buffup.app.ui.clientlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buffup.app.model.SettingsRepository
import com.buffup.app.model.VideoContent
import kotlinx.coroutines.launch

class ClientListViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _clientListLiveData = MutableLiveData<List<String>>()
    val clientListLiveData: LiveData<List<String>>
        get() = _clientListLiveData

    fun getClientList() {
        viewModelScope.launch {
            _clientListLiveData.postValue(settingsRepository.getClientList())
        }
    }

    fun setClient(client: String) {
        settingsRepository.setClientAccount(client)
    }
}