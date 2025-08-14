package com.example.appscheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import com.example.appscheduler.util.AppSchedulerConstants
import com.example.appscheduler.util.IntentUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlarmReceiver"
    }
    override fun onReceive(context: Context, intent: Intent?) {
        Log.i(TAG, "onReceive: $intent")
        val scheduleId = intent?.getLongExtra(AppSchedulerConstants.EXTRA_SCHEDULE_ID, 0L) ?: 0L
        val packageName =
            intent?.getStringExtra(AppSchedulerConstants.EXTRA_TARGET_APP_PACKAGE_NAME)

        if (scheduleId == 0L || packageName.isNullOrBlank()) {
            updateScheduleState(context, scheduleId, ScheduleState.FAILED)
            return
        }
        Log.i(TAG, "onReceive packageName: $packageName")
        try {
            IntentUtil.launchAppFromPackageName(context, packageName)
        } catch (exception: Exception) {
            Log.i(TAG, "failed to launch $packageName app")
            updateScheduleState(context, scheduleId, ScheduleState.FAILED)
            return
        }

        updateScheduleState(context, scheduleId, ScheduleState.SUCCESSFUL)
    }


    private fun updateScheduleState(context: Context, scheduleId: Long, state: ScheduleState) {
        CoroutineScope(Dispatchers.IO).launch {
            ScheduleRepository.getInstance(context).updateScheduleState(scheduleId, state)
        }
    }
}