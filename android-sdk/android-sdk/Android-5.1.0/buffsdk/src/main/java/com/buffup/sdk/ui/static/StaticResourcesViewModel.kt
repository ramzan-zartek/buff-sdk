package com.buffup.sdk.ui.static

import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class StaticResourcesViewModel(
    private val workDispatcher: CoroutineDispatcher,
    private val resourcesRepository: StaticResourcesRepository,
) : BaseViewModel() {
    private val resources = mutableMapOf<String, MutableLiveData<String?>>()

    fun getResource(sourceURL: String): MutableLiveData<String?> {
        return resources.getOrPut(sourceURL) { MutableLiveData(null) }
    }

    fun loadContent(sourceURL: String) {
        viewModelScope.launch(workDispatcher) {
            val content = resourcesRepository.getHTML(sourceURL)
            withContext(Dispatchers.Main) {
                val emitter = getResource(sourceURL)
                emitter.value = content
            }
        }
    }
}
