package com.buffup.app.ui.videolist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buffup.app.model.SettingsRepository
import com.buffup.app.model.VideoContent
import kotlinx.coroutines.launch

class VideoListViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _videoListLiveData = MutableLiveData<List<VideoContent>>()
    val videoListLiveData: LiveData<List<VideoContent>>
        get() = _videoListLiveData

    fun getVideoList() {
        viewModelScope.launch {
            _videoListLiveData.postValue(settingsRepository.getVideList())
        }
    }

    fun setVideo(videoContent: VideoContent) {
        settingsRepository.setVideoUrl(videoContent.url)
    }
}