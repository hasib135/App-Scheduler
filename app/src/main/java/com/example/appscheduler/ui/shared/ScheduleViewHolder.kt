package com.example.appscheduler.ui.shared

import android.graphics.BitmapFactory
import android.text.Spannable
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appscheduler.R
import com.example.appscheduler.databinding.ScheduleItemBinding
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleState
import java.text.SimpleDateFormat
import java.util.Date

class ScheduleViewHolder(
    private val binding: ScheduleItemBinding,
    private val isFinishFragment: Boolean,
    private val onItemClick: (Schedule) -> Unit)
    : RecyclerView.ViewHolder(binding.root) {

    fun bind(schedule: Schedule, query: String) {
        bindForSearchResult(schedule, query)

        schedule.icon?.let {
            val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size)
            binding.imageView.setImageBitmap(bitmap)
        }

        if (isFinishFragment) {
            binding.layoutState.setCardBackgroundColor(
                ContextCompat.getColor(binding.imageView.context,
                if (schedule.state == ScheduleState.SUCCESSFUL) R.color.success_background
                else R.color.failed_background))
        } else {
            binding.root.setOnClickListener {
                onItemClick(schedule)
            }
            // TODO: Schedule selection mode on long click
            binding.layoutState.visibility = View.GONE
        }
    }

    fun bindForSearchResult(schedule: Schedule, query: String) {
        binding.textViewTitle.text = highlightText(schedule.title, query)
        binding.textViewName.text = highlightText(schedule.appName, query)
        binding.textViewState.text = highlightText(schedule.state.name, query)

        val date = Date(schedule.scheduledTimeInMillis)
        val formattedDate = SimpleDateFormat("MMM dd, yyyy").format(date)
        val formatedTime = SimpleDateFormat("hh:mm a").format(date)

        binding.textViewDate.text = highlightText(formattedDate, query)
        binding.textViewTime.text = highlightText(formatedTime, query)
    }

    private fun highlightText(fullText: String, query: String): Spannable {
        val spannable = SpannableString(fullText)
        if (query.isBlank()) return spannable

        val lowerFullText = fullText.lowercase()
        val lowerQuery = query.lowercase()

        var startIndex = lowerFullText.indexOf(lowerQuery)
        while (startIndex >= 0) {
            val endIndex = startIndex + query.length
            // Apply background color span or style span
            spannable.setSpan(
                BackgroundColorSpan(
                    ContextCompat.getColor(binding.imageView.context, R.color.highlightTextColor)),
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            startIndex = lowerFullText.indexOf(lowerQuery, endIndex)
        }
        return spannable
    }
}