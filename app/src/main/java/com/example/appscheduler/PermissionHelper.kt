package com.example.appscheduler

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

class PermissionHelper(private val activity: AppCompatActivity) {

    var onAllGranted: (() -> Unit)? = null
    var onPermissionDenied: ((PermissionType) -> Unit)? = null

    private val overlayLauncher =
        activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkAndContinue()
        }

    private val exactAlarmLauncher =
        activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkAndContinue()
        }

    private val notificationLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            checkAndContinue()
        }

    private val batterySettingsLauncher =
        activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // Nothing
        }

    fun ensurePermissions() {
        val missing = getMissingPermissions()
        if (missing.isEmpty()) {
            onAllGranted?.invoke()
            return
        }
        showPermissionDialog(missing)
    }

    /** Find missing permissions */
    private fun getMissingPermissions(): List<PermissionType> {
        val missing = mutableListOf<PermissionType>()

        if (!Settings.canDrawOverlays(activity)) {
            missing.add(PermissionType.OVERLAY)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = activity.getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                missing.add(PermissionType.EXACT_ALARM)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            missing.add(PermissionType.NOTIFICATIONS)
        }

        return missing
    }

    private fun showPermissionDialog(missing: List<PermissionType>) {
        val message = activity.getString(
            R.string.permission_required_message,
            missing.joinToString("\n") { "• $it" }
        )

        AlertDialog.Builder(activity)
            .setTitle(ContextCompat.getString(activity, R.string.permission_required_title))
            .setMessage(message)
            .setPositiveButton(ContextCompat.getString(activity,
                R.string.permission_popup_grant_button_text)) { _, _ ->
                requestNextPermission()
            }
            .setNegativeButton(ContextCompat.getString(activity,
                R.string.permission_popup_cancel_button_text)) { _, _ ->
                missing.forEach { onPermissionDenied?.invoke(it) }
            }
            .setCancelable(false)
            .show()
    }

    private fun requestNextPermission() {
        val missing = getMissingPermissions()
        if (missing.isEmpty()) {
            onAllGranted?.invoke()
            return
        }

        when (missing.first()) {
            PermissionType.OVERLAY -> {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                    .setData("package:${activity.packageName}".toUri())
                overlayLauncher.launch(intent)
            }

            PermissionType.EXACT_ALARM -> {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                exactAlarmLauncher.launch(intent)
            }

            PermissionType.NOTIFICATIONS -> {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun checkAndContinue() {
        val missing = getMissingPermissions()
        if (missing.isEmpty()) {
            handleAllGranted()
        } else {
            requestNextPermission()
        }
    }

    private fun handleAllGranted() {
        maybeShowBatteryOptimizationDialog()
        onAllGranted?.invoke()
    }

    private fun maybeShowBatteryOptimizationDialog() {
        if (PreferenceManager.getInstance().batteryDialogPopupShown) return

        AlertDialog.Builder(activity)
            .setTitle(ContextCompat.getString(activity,
                R.string.enable_unrestricted_background_popup_title))
            .setMessage(
                ContextCompat.getString(activity,
                    R.string.enable_unrestricted_background_popup_msg))
            .setPositiveButton(
                ContextCompat.getString(activity,
                    R.string.enable_unrestricted_background_popup_positive_button_text)) { _, _ ->
                PreferenceManager.getInstance().batteryDialogPopupShown = true
                openBatteryOptimizationSettings()
            }
            .setNegativeButton(ContextCompat.getString(activity,
                R.string.enable_unrestricted_background_popup_negative_button_text)) { _, _ ->
                PreferenceManager.getInstance().batteryDialogPopupShown = true
            }
            .setCancelable(false)
            .show()
    }

    private fun openBatteryOptimizationSettings() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        if (intent.resolveActivity(activity.packageManager) == null) {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${activity.packageName}".toUri()
            }.also { batterySettingsLauncher.launch(it) }
        } else {
            batterySettingsLauncher.launch(intent)
        }
    }
}
