package com.example.appscheduler

import android.content.Context
import androidx.core.content.edit
import com.example.appscheduler.util.AppSchedulerConstants

class PreferenceManager private constructor(context: Context) {
    private val sharedPref = context.getSharedPreferences(
        AppSchedulerConstants.PREF_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        @Volatile private var instance: PreferenceManager? = null

        fun initialize(context: Context) {
            instance ?: synchronized(this) {
                instance ?: PreferenceManager(context.applicationContext).also {
                    instance = it
                }
            }
        }

        fun getInstance(): PreferenceManager {
            return instance ?: throw IllegalStateException(
                "PreferenceManager must be initialized first"
            )
        }
    }

    var batteryDialogPopupShown: Boolean
        get() = sharedPref.getBoolean(AppSchedulerConstants.PREF_KEY_BATTERY_DIALOG_SHOWN, false)
        set(value) = sharedPref.edit {
            putBoolean(AppSchedulerConstants.PREF_KEY_BATTERY_DIALOG_SHOWN, value)
        }

    fun clear() {
        sharedPref.edit { clear() }
    }
}