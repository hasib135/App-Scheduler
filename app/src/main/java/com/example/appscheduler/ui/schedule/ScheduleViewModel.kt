package com.example.appscheduler.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "ScheduleViewModel"
    }

    private val scheduleRepository by lazy {
        ScheduleRepository.getInstance(getApplication<Application>().applicationContext)
    }

    val pendingSchedules: LiveData<List<Schedule>> = scheduleRepository.getAllPendingSchedule()
}