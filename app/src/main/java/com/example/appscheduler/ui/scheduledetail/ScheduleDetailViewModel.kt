package com.example.appscheduler.ui.scheduledetail

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.appscheduler.AlarmReceiver
import com.example.appscheduler.util.AppSchedulerConstants
import com.example.appscheduler.R
import com.example.appscheduler.util.BitmapConverter
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import kotlinx.coroutines.launch

class ScheduleDetailViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "AddScheduleViewModel"
    }

    private val scheduleRepository by lazy {
        ScheduleRepository.getInstance(getContext())
    }

    private val _selectedAppName = MutableLiveData<String?>()
    val selectedAppName: LiveData<String?> = _selectedAppName

    private val _selectedAppIcon = MutableLiveData<Bitmap?>()
    val selectedAppIcon: LiveData<Bitmap?> = _selectedAppIcon

    private val _dataStatus = MutableLiveData<DataStatus>(DataStatus.Idle)
    val dataStatus: LiveData<DataStatus> = _dataStatus

    private fun getContext(): Context {
        return getApplication<Application>().applicationContext
    }

    fun clearSaveStatus() {
        _dataStatus.value = DataStatus.Idle
    }

    fun setSelectedApp(name: String, icon: Bitmap?) {
        _selectedAppName.value = name
        _selectedAppIcon.value = icon
    }

    fun saveSchedule(title: String, pkg: String, scheduledTimeInMillis: Long, scheduleId: Long) {
        val name = _selectedAppName.value

        Log.i(TAG, "saveSchedule pkg: $pkg, name: $name, title: $title, scheduledTimeInMillis: $scheduledTimeInMillis")

        viewModelScope.launch {
            if (scheduleId != 0L
                && scheduleRepository.getStateOfSchedule(scheduleId) != ScheduleState.PENDING) {
                _dataStatus.postValue(DataStatus.SaveError(ContextCompat.getString(
                    getContext(), R.string.error_msg_already_executed)))
                return@launch
            }

            if (pkg.isNullOrBlank() || name.isNullOrBlank() || title.isNullOrBlank()) {
                _dataStatus.postValue(DataStatus.SaveError(ContextCompat.getString(
                    getContext(), R.string.error_msg_all_fields_are_not_filled)))
                return@launch
            }

            if (scheduledTimeInMillis <= System.currentTimeMillis()) {
                _dataStatus.postValue(DataStatus.SaveError(ContextCompat.getString(
                    getContext(), R.string.error_msg_invalid_date_time)))
                return@launch
            }

            try {
                val schedule = Schedule(
                    id = scheduleId,
                    title = title,
                    appName = name,
                    packageName = pkg,
                    scheduledTimeInMillis = scheduledTimeInMillis,
                    state = ScheduleState.PENDING,
                    icon = _selectedAppIcon.value?.let {
                        BitmapConverter().fromBitmap(
                            it
                        )
                    }
                )

                var newScheduleId = scheduleId
                if (scheduleId == 0L) {
                    newScheduleId = scheduleRepository.insert(schedule)
                } else {
                    scheduleRepository.update(schedule)
                }

                if (scheduleId != newScheduleId) cancelSchedule(scheduleId)
                scheduleOrUpdateAlarm(newScheduleId, scheduledTimeInMillis, pkg)
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to create schedule", exception)
                _dataStatus.postValue(DataStatus.SaveError(ContextCompat.getString(
                    getContext(), R.string.error_msg_schedule_creation_failed)))
                return@launch
            }
            _dataStatus.postValue(DataStatus.SaveSuccess)
        }
    }


    private fun scheduleOrUpdateAlarm(
        scheduleId: Long,
        scheduledTimeInMillis: Long,
        targetPackage: String) {
        if (scheduledTimeInMillis == 0L) return
        val alarmManager = getContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(getContext(), AlarmReceiver::class.java).apply {
            putExtra(AppSchedulerConstants.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AppSchedulerConstants.EXTRA_TARGET_APP_PACKAGE_NAME, targetPackage)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            getContext(),
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && !alarmManager.canScheduleExactAlarms()) {
            Log.e(TAG, "Alarm Permission not given")
            _dataStatus.postValue(DataStatus.SaveError(ContextCompat.getString(
                getContext(), R.string.error_msg_permission_not_given)))
            return
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            scheduledTimeInMillis,
            pendingIntent
        )
    }

    private fun cancelSchedule(scheduleId: Long) {
        val context = getApplication<Application>().applicationContext
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    fun deleteSchedule(schedule: Schedule) {
        viewModelScope.launch {
            var deleteCount = 0
            try {
                cancelSchedule(schedule.id)
                deleteCount = scheduleRepository.delete(schedule)
            } catch (exception: Exception) {
                _dataStatus.postValue(DataStatus.DeleteError(ContextCompat.getString(
                    getContext(), R.string.error_msg_schedule_delete_failed)))
                return@launch
            }

            if (deleteCount == 0) {
                _dataStatus.postValue(DataStatus.DeleteError(ContextCompat.getString(
                    getContext(), R.string.error_msg_schedule_already_deleted)))
            } else {
                _dataStatus.postValue(DataStatus.DeleteSuccess)
            }
        }
    }
}
