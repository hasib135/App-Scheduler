package com.example.appscheduler.ui.appchooser

import android.content.pm.ApplicationInfo
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appscheduler.databinding.ItemAppChooserBinding

class AppChooserListAdapter(
    private var apps: List<ApplicationInfo>,
    private val onItemClick: (ApplicationInfo) -> Unit
) : RecyclerView.Adapter<AppChooserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppChooserViewHolder {
        val binding = ItemAppChooserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return AppChooserViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: AppChooserViewHolder, position: Int) {
        holder.bind(apps[position])
    }

    override fun getItemCount(): Int = apps.size

    fun updateApps(newApps: List<ApplicationInfo>) {
        apps = newApps
        notifyDataSetChanged()
    }
}