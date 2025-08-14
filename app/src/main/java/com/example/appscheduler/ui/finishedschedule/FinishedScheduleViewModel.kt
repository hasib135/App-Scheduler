package com.example.appscheduler.ui.finishedschedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository

class FinishedScheduleViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "FinishedScheduleViewModel"
    }

    private val scheduleRepository by lazy {
        ScheduleRepository.getInstance(getApplication<Application>().applicationContext)
    }

    val finishedSchedules: LiveData<List<Schedule>> = scheduleRepository.getAllFinishedSchedule()

    fun getSearchResultOnFinishedSchedules(query: String): LiveData<List<Schedule>> =
        scheduleRepository.getSearchResultOnFinishedSchedules(query)
}