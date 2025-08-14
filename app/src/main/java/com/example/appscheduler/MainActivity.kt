package com.example.appscheduler

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.appscheduler.databinding.ActivityMainBinding
import com.example.appscheduler.ui.scheduledetail.ScheduleDetailFragment
import com.example.appscheduler.ui.finishedschedule.FinishedScheduleFragment
import com.example.appscheduler.ui.schedule.ScheduleFragment
import com.google.android.material.bottomnavigation.BottomNavigationView


class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PreferenceManager.initialize(this)
        val permissionHelper = PermissionHelper(this).apply {
            onAllGranted = {
                Log.i(TAG, "onAllGranted")
            }
            onPermissionDenied = { denied ->
                Log.i(TAG, "onPermissionDenied: $denied")
                finish()
            }
        }

        permissionHelper.ensurePermissions()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ScheduleFragment())
                .commit()
        }

        val bottomNavigationView: BottomNavigationView = binding.navView

        bottomNavigationView.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.upcoming_schedules -> ScheduleFragment()
                R.id.finished_schedules -> FinishedScheduleFragment()
                else -> null
            }
            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, it)
                    .commit()
                true
            } ?: false
        }

        supportFragmentManager.addOnBackStackChangedListener {
            val fragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
            bottomNavigationView.visibility = if (fragment is ScheduleDetailFragment) View.GONE else View.VISIBLE
            invalidateMenu()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed();
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}