package com.imaldi.dicoding_event_app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.databinding.ItemEventCarouselBinding
import com.imaldi.dicoding_event_app.databinding.ItemEventListBinding

class EventAdapter(
    private val layoutType: LayoutType = LayoutType.VERTICAL,
    private val onItemClick: (EventItem) -> Unit
) : ListAdapter<EventItem, RecyclerView.ViewHolder>(DIFF_CALLBACK) {

    enum class LayoutType {
        VERTICAL,
        HORIZONTAL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (layoutType) {
            LayoutType.VERTICAL -> {
                val binding = ItemEventListBinding.inflate(inflater, parent, false)
                VerticalViewHolder(binding)
            }
            LayoutType.HORIZONTAL -> {
                val binding = ItemEventCarouselBinding.inflate(inflater, parent, false)
                HorizontalViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val event = getItem(position)
        when (holder) {
            is VerticalViewHolder -> holder.bind(event)
            is HorizontalViewHolder -> holder.bind(event)
        }
    }

    inner class VerticalViewHolder(
        private val binding: ItemEventListBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: EventItem) {
            binding.tvEventName.text = event.name
            binding.tvEventOwner.text = event.ownerName
            binding.tvEventTime.text = event.beginTime
            val imageUrl = event.imageLogo.ifBlank { event.mediaCover }
            Glide.with(binding.root.context)
                .load(imageUrl)
                .into(binding.ivEvent)
            binding.root.setOnClickListener { onItemClick(event) }
        }
    }

    inner class HorizontalViewHolder(
        private val binding: ItemEventCarouselBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: EventItem) {
            binding.tvEventName.text = event.name
            binding.tvEventTime.text = event.beginTime
            val imageUrl = event.imageLogo.ifBlank { event.mediaCover }
            Glide.with(binding.root.context)
                .load(imageUrl)
                .into(binding.ivEvent)
            binding.root.setOnClickListener { onItemClick(event) }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EventItem>() {
            override fun areItemsTheSame(oldItem: EventItem, newItem: EventItem): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: EventItem, newItem: EventItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}
