package com.example.appscheduler.ui.appchooser

import android.content.pm.ApplicationInfo
import androidx.recyclerview.widget.RecyclerView
import com.example.appscheduler.databinding.ItemAppChooserBinding

class AppChooserViewHolder(
    private val binding: ItemAppChooserBinding,
    private val onItemClick: (ApplicationInfo) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(appInfo: ApplicationInfo) {
        val pm = itemView.context.packageManager
        val appName = pm.getApplicationLabel(appInfo).toString()
        val icon = pm.getApplicationIcon(appInfo)

        binding.appName.text = appName
        binding.appIcon.setImageDrawable(icon)

        binding.root.setOnClickListener {
            onItemClick(appInfo)
        }
    }
}