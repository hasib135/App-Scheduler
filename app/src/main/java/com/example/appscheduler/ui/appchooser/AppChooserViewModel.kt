package com.example.appscheduler.ui.appchooser

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AppChooserViewModel(application: Application) : AndroidViewModel(application) {

    private val _apps = MutableLiveData<List<ApplicationInfo>>()
    val apps: LiveData<List<ApplicationInfo>> = _apps

    private val pm: PackageManager = application.packageManager

    init {
        loadApps()
    }

    @VisibleForTesting
    fun loadApps() {
        viewModelScope.launch {
            val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                pm.getInstalledApplications(PackageManager.GET_META_DATA)
            }.filter {
                pm.getLaunchIntentForPackage(it.packageName) != null
            }.sortedBy {
                pm.getApplicationLabel(it).toString()
            }

            _apps.postValue(apps)
        }
    }
}
