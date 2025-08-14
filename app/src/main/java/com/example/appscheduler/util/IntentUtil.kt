package com.example.appscheduler.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.appscheduler.R
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.ui.scheduledetail.ScheduleDetailFragment


object IntentUtil {

    private const val TAG = "IntentUtil"

    fun launchAppFromPackageName(context: Context, appPackageName: String) {
        val appIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            `package` = appPackageName
        }

        val activityList =
            context.applicationContext.packageManager.queryIntentActivities(appIntent, 0)
        Log.i(TAG, "launchAppFromPackageName $appIntent")
        if (activityList.isNotEmpty()) {
            appIntent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            context.applicationContext.startActivity(appIntent)
        }
    }

    fun launchScheduleFragment(activity : Activity, schedule: Schedule? = null) {
        val fragment = ScheduleDetailFragment()

        schedule?.let {
            val bundle = Bundle()
            bundle.putParcelable(AppSchedulerConstants.BUNDLE_KEY_SCHEDULE, it)
            fragment.arguments = bundle
        }

        (activity as AppCompatActivity).supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

}