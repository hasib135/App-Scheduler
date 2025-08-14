package com.example.appscheduler.ui.shared

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.appscheduler.databinding.ScheduleItemBinding
import com.example.appscheduler.model.Schedule

class ScheduleListAdapter(
    private val isFinishFragment: Boolean,
    private val onItemClick: (Schedule) -> Unit
) : ListAdapter<Schedule, ScheduleViewHolder>(DiffCallback) {
    companion object {
        private const val PAYLOAD_SEARCH = "payload_search"
    }

    private var currentSearchQuery: String = ""

    fun setSearchQuery(query: String) {
        if (!isFinishFragment) return
        currentSearchQuery = query
        notifyItemRangeChanged(0, itemCount, PAYLOAD_SEARCH)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val binding = ScheduleItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return ScheduleViewHolder(binding, isFinishFragment, onItemClick)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        onBindViewHolder(holder, position, emptyList<Any>().toMutableList())
    }

    override fun onBindViewHolder(
        holder: ScheduleViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty() && !payloads.contains(PAYLOAD_SEARCH)) {
            holder.bind(getItem(position), currentSearchQuery)
        } else {
            holder.bindForSearchResult(getItem(position), currentSearchQuery)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<Schedule>() {
        override fun areItemsTheSame(oldItem: Schedule, newItem: Schedule) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Schedule, newItem: Schedule) =
            oldItem == newItem
    }
}