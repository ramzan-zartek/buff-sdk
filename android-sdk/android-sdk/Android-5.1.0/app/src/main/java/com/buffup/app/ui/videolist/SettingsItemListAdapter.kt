package com.buffup.app.ui.videolist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buffup.app.R

class SettingsItemListAdapter<T>(
    private val onItemSelected: (item: T) -> Unit
) : RecyclerView.Adapter<SettingsItemListAdapter<T>.SettingsItemViewHolder>() {

    private val list = mutableListOf<SettingsAdapterItem<T>>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SettingsItemViewHolder {
        return SettingsItemViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_settings, parent, false))
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: SettingsItemViewHolder, position: Int) {
        holder.setContent(list[position])
    }

    fun updateList(list: List<SettingsAdapterItem<T>>) {
        this.list.clear()
        this.list.addAll(list)
        notifyDataSetChanged()
    }

    inner class SettingsItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.textView)

        fun setContent(item: SettingsAdapterItem<T>) {
            textView.text = item.title
            itemView.setOnClickListener {
                onItemSelected.invoke(item.content)
            }
        }
    }
}