package com.android.tvapp.ui.streamlist

import android.view.ViewGroup
import androidx.leanback.widget.Presenter
import com.android.tvapp.model.StreamState
import com.android.tvapp.ui.streamlist.views.DefaultCardView

class StreamListPresenter : Presenter() {
    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val cardView = DefaultCardView(parent.context, null).apply {
            isFocusable = true
            isFocusableInTouchMode = true
        }

        return ViewHolder(cardView)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any) {
        val streamState = item as StreamState
        val cardView = viewHolder.view as DefaultCardView

        cardView.apply {
            setTitle(streamState.title)
        }
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder?) {}
}
