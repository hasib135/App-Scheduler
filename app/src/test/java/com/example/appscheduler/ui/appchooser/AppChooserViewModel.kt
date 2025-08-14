package com.example.appscheduler.ui.appchooser

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P, Build.VERSION_CODES.TIRAMISU])
class AppChooserViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val mockPackageManager: PackageManager = mockk(relaxed = true)
    private val mockApplication: Application = mockk()
    private lateinit var viewModel: AppChooserViewModel

    @Before
    fun setup() {
        every { mockApplication.packageManager } returns mockPackageManager
        every { mockApplication.applicationContext } returns mockApplication

        viewModel = AppChooserViewModel(mockApplication)
    }

    fun <T> LiveData<T>.getValueSync(): T? {
        var value: T? = null
        val observer = Observer<T> { value = it }
        observeForever(observer)
        removeObserver(observer)
        return value
    }

    private fun createMockAppInfo(packageName: String, name: String): ApplicationInfo {
        return ApplicationInfo().apply {
            this.packageName = packageName
            this.name = name
            sourceDir = "/test/$packageName"
            publicSourceDir = "/test/$packageName"
        }
    }

    @Test
    fun `loadApps should filter and sort apps`() = runTest {
        val mockApps = listOf(
            createMockAppInfo("com.test.app1", "App Z"),
            createMockAppInfo("com.test.app2", "App A"),
            createMockAppInfo("com.system.app", "System App").apply {
                flags = ApplicationInfo.FLAG_SYSTEM
            }
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            every {
                mockPackageManager.getInstalledApplications(any<PackageManager.ApplicationInfoFlags>())
            } returns mockApps
        } else {
            every {
                mockPackageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            } returns mockApps
        }

        every { mockPackageManager.getLaunchIntentForPackage("com.test.app1") } returns mockk()
        every { mockPackageManager.getLaunchIntentForPackage("com.test.app2") } returns mockk()
        every { mockPackageManager.getLaunchIntentForPackage("com.system.app") } returns null

        every { mockPackageManager.getApplicationLabel(any()) } answers {
            val appInfo = firstArg<ApplicationInfo>()
            appInfo.name // We set this in createMockAppInfo
        }

        viewModel.loadApps()
        val result = viewModel.apps.getValueSync()!!

        assert(result.size == 2)
        assert(result[0].packageName == "com.test.app2")
        assert(result[1].packageName == "com.test.app1")
    }

    @Test
    fun `loadApps should handle empty list`() = runTest {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            every {
                mockPackageManager.getInstalledApplications(any<PackageManager.ApplicationInfoFlags>())
            } returns emptyList()
        } else {
            every {
                mockPackageManager.getInstalledApplications(any<Int>())
            } returns emptyList()
        }

        viewModel.loadApps()
        val result = viewModel.apps.getValueSync()!!

        assert(result.isEmpty())
    }
}