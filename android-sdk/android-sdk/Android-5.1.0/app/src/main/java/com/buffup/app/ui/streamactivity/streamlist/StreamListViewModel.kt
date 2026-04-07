package com.buffup.app.ui.streamactivity.streamlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buffup.app.model.StreamState
import com.buffup.app.model.ViewResult
import com.buffup.app.utils.StreamUITransformer
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.models.stream.StreamListResultListener
import com.buffup.sdk.models.stream.StreamSummaryList

class StreamListViewModel(
    private val streamUITransformer: StreamUITransformer
) : ViewModel() {

    private val streamProvider = KoinSDKComponent.instanceOrNull()?.getStreamProvider()
    private val _streamsResult = MutableLiveData<ViewResult<List<StreamState>>>()
    val streamsResult: LiveData<ViewResult<List<StreamState>>> = _streamsResult

    fun getStreamList() {
        _streamsResult.value = ViewResult.Loading
        streamProvider?.getStreamList(
            size = 50,
            streamListResultListener = object :
                StreamListResultListener {

                override fun onError(t: Throwable?) {
                    _streamsResult.value = ViewResult.Error(t)
                }

                override fun onSuccess(list: StreamSummaryList) {
                    _streamsResult.value =
                        ViewResult.Content(list.data
                            .map { streamUITransformer.convertToStreamState(it) })
                }
            })
    }
}
