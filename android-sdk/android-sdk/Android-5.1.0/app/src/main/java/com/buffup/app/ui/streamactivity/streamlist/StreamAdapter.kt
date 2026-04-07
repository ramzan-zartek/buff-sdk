package com.buffup.app.ui.streamactivity.streamlist

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buffup.app.R
import com.buffup.app.model.StreamFinished
import com.buffup.app.model.StreamFuture
import com.buffup.app.model.StreamLive
import com.buffup.app.model.StreamState
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso

class StreamAdapter(
    context: Context,
    private val clickListener: StreamClickListener
) : RecyclerView.Adapter<StreamAdapter.StreamHolder>() {

    private val picasso = Picasso.get()
    private val items = mutableListOf<StreamState>()
    private val logoHeight = context.resources.getDimensionPixelSize(R.dimen.logo_height)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StreamAdapter.StreamHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return when (viewType) {
            R.layout.item_stream_live -> LiveStreamHolder(itemView)
            R.layout.item_stream_future -> FutureStreamHolder(itemView)
            else -> FinishedStreamHolder(itemView)
        }
    }

    override fun onBindViewHolder(streamHolder: StreamHolder, position: Int) {
        streamHolder.bind(items[position])
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is StreamLive -> R.layout.item_stream_live
            is StreamFinished -> R.layout.item_stream_finished
            is StreamFuture -> R.layout.item_stream_future
        }
    }

    override fun getItemCount() = items.size

    fun setItems(items: List<StreamState>) {
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()
    }

    abstract inner class StreamHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val streamTitleText by lazy { itemView.findViewById<TextView>(R.id.streamTitleText) }
        private val emptyImageLayout by lazy { itemView.findViewById<FrameLayout>(R.id.emptyImageLayout) }
        private val streamImage by lazy { itemView.findViewById<ImageView>(R.id.streamImage) }
        private val streamLogo by lazy { itemView.findViewById<ImageView>(R.id.streamLogo) }
        private val streamDescriptionText by lazy { itemView.findViewById<TextView>(R.id.streamDescriptionText) }

        open fun bind(item: StreamState) {
            streamTitleText.text = item.title
            itemView.setOnClickListener {
                clickListener.onStreamClick(item.id)
            }
            streamDescriptionText.text = item.description

            if (item.imageURL == null) {
                emptyImageLayout.visibility = VISIBLE
            } else {
                picasso.load(item.imageURL)
                    .into(streamImage, object : Callback {
                        override fun onSuccess() {
                            emptyImageLayout.visibility = INVISIBLE
                        }

                        override fun onError(e: Exception?) {
                            emptyImageLayout.visibility = VISIBLE
                        }
                    })
            }

            picasso.load(item.logoImageURL).into(streamLogo)
        }
    }

    inner class LiveStreamHolder(itemView: View) : StreamHolder(itemView) {

        override fun bind(item: StreamState) {
            super.bind(item)
            itemView.setOnClickListener {
                clickListener.onPlayClick(item)
            }
            itemView.findViewById<ImageView>(R.id.playButton).setOnClickListener {
                clickListener.onPlayClick(item)
            }
        }
    }

    inner class FutureStreamHolder(itemView: View) : StreamHolder(itemView) {
        private val remindButton by lazy { itemView.findViewById<ImageButton>(R.id.remindButton) }
        private val streamStateText by lazy { itemView.findViewById<TextView>(R.id.streamStateText) }

        override fun bind(item: StreamState) {
            super.bind(item)
            remindButton.setOnClickListener {
                clickListener.onRemindClick(item.id)
            }
        }
    }

    inner class FinishedStreamHolder(itemView: View) : StreamHolder(itemView) {

        override fun bind(item: StreamState) {
            super.bind(item)
            with(item as StreamFinished) {
                itemView.setOnClickListener {
                    clickListener.onPlayClick(item)
                }
            }
        }
    }
}

interface StreamClickListener {
    fun onStreamClick(id: String)
    fun onPlayClick(streamState: StreamState)
    fun onRemindClick(id: String)
}
