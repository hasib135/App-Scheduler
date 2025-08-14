package com.example.appscheduler.ui.scheduledetail

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ScheduleDetailViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var viewModel: ScheduleDetailViewModel
    private val mockApplication: Application = mockk(relaxed = true)
    private val mockContext: Context = mockk(relaxed = true)
    private val mockRepository: ScheduleRepository = mockk(relaxed = true)
    private val mockAlarmManager: AlarmManager = mockk(relaxed = true)
    private val mockBitmap: Bitmap = mockk(relaxed = true)
    private val mockPendingIntent: PendingIntent = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        every { mockApplication.applicationContext } returns mockContext
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager
        every { mockContext.getString(any()) } answers { firstArg<Int>().toString() }

        mockkObject(ScheduleRepository)
        every { ScheduleRepository.getInstance(any()) } returns mockRepository

        mockkStatic(Log::class)
        every { Log.i(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0

        mockkStatic(PendingIntent::class)
        every {
            PendingIntent.getBroadcast(
                any(),
                any(),
                any(),
                any()
            )
        } returns mockPendingIntent

        viewModel = ScheduleDetailViewModel(mockApplication)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(ScheduleRepository)
        unmockkStatic(Log::class)
        unmockkStatic(PendingIntent::class)
    }

    fun <T> LiveData<T>.getValueSync(): T? {
        var value: T? = null
        val observer = Observer<T> { value = it }
        observeForever(observer)
        removeObserver(observer)
        return value
    }

    @Test
    fun `setSelectedApp should update LiveData`() {
        val testName = "Test App"
        val testIcon = mockBitmap

        viewModel.setSelectedApp(testName, testIcon)

        assert(testName == viewModel.selectedAppName.value)
        assert(testIcon == viewModel.selectedAppIcon.value)
    }

    @Test
    fun `saveSchedule should return error when fields are empty`() = runTest {
        viewModel.saveSchedule("", "", 0L, 0L)

        val result = viewModel.dataStatus.getValueSync()
        assert(result is DataStatus.SaveError)
    }

    @Test
    fun `saveSchedule should return error for past time`() = runTest {
        val pastTime = System.currentTimeMillis() - 1000
        viewModel.setSelectedApp("App", mockBitmap)

        viewModel.saveSchedule("Title", "pkg", pastTime, 0L)

        val result = viewModel.dataStatus.getValueSync()
        assert(result is DataStatus.SaveError)
    }

    @Test
    fun `saveSchedule should return error for non-pending existing schedule`() = runTest {
        val futureTime = System.currentTimeMillis() + 10000
        viewModel.setSelectedApp("App", mockBitmap)
        coEvery { mockRepository.getStateOfSchedule(any()) } returns ScheduleState.SUCCESSFUL

        viewModel.saveSchedule("Title", "pkg", futureTime, 1L)

        val result = viewModel.dataStatus.getValueSync()

        assert(result is DataStatus.SaveError)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun `saveSchedule should schedule alarm for new schedule`() = runTest {
        val futureTime = System.currentTimeMillis() + 10000
        viewModel.setSelectedApp("App", mockBitmap)
        coEvery { mockRepository.getStateOfSchedule(any()) } returns ScheduleState.PENDING
        coEvery { mockRepository.insert(any()) } returns 1L
        coJustRun { mockRepository.update(any()) }
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager

        viewModel.saveSchedule("Title", "pkg", futureTime, 0L)
        val result = viewModel.dataStatus.getValueSync()

        assert(result is DataStatus.SaveSuccess)
        verify { mockAlarmManager.setExactAndAllowWhileIdle(any(), any(), any()) }
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun `saveSchedule should update alarm for existing schedule`() = runTest {
        val futureTime = System.currentTimeMillis() + 10000
        viewModel.setSelectedApp("App", mockBitmap)
        coEvery { mockRepository.getStateOfSchedule(any()) } returns ScheduleState.PENDING
        coJustRun { mockRepository.update(any()) }
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager
        every {
            PendingIntent.getBroadcast(
                any(),
                any(),
                any(),
                any()
            )
        } returns mockPendingIntent

        viewModel.saveSchedule("Title", "pkg", futureTime, 1L)
        val result = viewModel.dataStatus.getValueSync()

        assert(result is DataStatus.SaveSuccess)
        verify { mockAlarmManager.setExactAndAllowWhileIdle(any(), any(), any()) }
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S])
    fun `saveSchedule should handle permission error`() = runTest {
        val futureTime = System.currentTimeMillis() + 10000
        viewModel.setSelectedApp("App", mockBitmap)
        coEvery { mockRepository.getStateOfSchedule(any()) } returns ScheduleState.PENDING
        coEvery { mockRepository.insert(any()) } returns 1L
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager
        every { mockAlarmManager.canScheduleExactAlarms() } returns false

        viewModel.saveSchedule("Title", "pkg", futureTime, 0L)

        val result = viewModel.dataStatus.getValueSync()

        assert(result is DataStatus.SaveError)
    }

    @Test
    fun `clearSaveStatus should reset status to Idle`() {
        viewModel.clearSaveStatus()

        assert(DataStatus.Idle == viewModel.dataStatus.value)
    }

    @Test
    fun `deleteSchedule should post DeleteSuccess when repository deletes item`() = runTest {
        val testSchedule = Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.PENDING,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        )
        coEvery { mockRepository.delete(testSchedule) } returns 1
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager


        viewModel.deleteSchedule(testSchedule)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.dataStatus.value
        assert(state is DataStatus.DeleteSuccess)
        verify { mockAlarmManager.cancel(any(PendingIntent::class)) }
    }

    @Test
    fun `deleteSchedule should post DeleteError when repository returns zero deletions`() = runTest {
        val testSchedule = Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.PENDING,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        )
        coEvery { mockRepository.delete(testSchedule) } returns 0
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager
        val errorMessage = "Schedule already deleted"
        every { mockContext.getString(any()) } returns errorMessage

        viewModel.deleteSchedule(testSchedule)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.dataStatus.value
        assert(state is DataStatus.DeleteError)
        assert(errorMessage == (state as DataStatus.DeleteError).message)
        verify { mockAlarmManager.cancel(any(PendingIntent::class)) }
    }

    @Test
    fun `deleteSchedule should handle exceptions of database`() = runTest {
        val testSchedule = Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.PENDING,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        )
        val exception = Exception("Database error")
        coEvery { mockRepository.delete(testSchedule) } throws exception
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager

        viewModel.deleteSchedule(testSchedule)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.dataStatus.value
        assert(state is DataStatus.DeleteError)
        verify { mockAlarmManager.cancel(any(PendingIntent::class)) }
    }

    @Test
    fun `deleteSchedule should handle exceptions of AlarmManager cancel`() = runTest {
        val testSchedule = Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.PENDING,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        )
        val exception = Exception("Alarm manager error")
        every { mockContext.getSystemService(Context.ALARM_SERVICE) } returns mockAlarmManager
        coEvery { mockAlarmManager.cancel(any(PendingIntent::class)) } throws exception

        viewModel.deleteSchedule(testSchedule)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.dataStatus.value
        assert(state is DataStatus.DeleteError)
        coVerify(exactly = 0) { mockRepository.delete(any())}
    }
}