package com.example.appscheduler.ui

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.appscheduler.AlarmReceiver
import com.example.appscheduler.util.AppSchedulerConstants
import com.example.appscheduler.util.IntentUtil
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import io.mockk.MockKAnnotations
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmReceiverTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private val mockContext: Context = mockk(relaxed = true)
    private val mockIntent: Intent = mockk(relaxed = true)
    private val mockRepository: ScheduleRepository = mockk(relaxed = true)
    private val receiver = AlarmReceiver()

    private val scheduleId = 123L
    private val packageName = "com.example.testapp"

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        mockkObject(ScheduleRepository)
        mockkObject(IntentUtil)

        every { ScheduleRepository.getInstance(any()) } returns mockRepository

        mockkStatic(Log::class)
        every { Log.i(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0

        every { mockIntent.getLongExtra(
            AppSchedulerConstants.EXTRA_SCHEDULE_ID, 0L) } returns scheduleId
        every { mockIntent.getStringExtra(
            AppSchedulerConstants.EXTRA_TARGET_APP_PACKAGE_NAME) } returns packageName
        justRun { IntentUtil.launchAppFromPackageName(any(), any()) }
    }

    @After
    fun tearDown() {
        unmockkObject(ScheduleRepository)
        unmockkObject(IntentUtil)
        unmockkStatic(Log::class)
    }

    @Test
    fun `onReceive should launch app and update state to SUCCESSFUL on valid intent`()
    = testScope.runTest {
        receiver.onReceive(mockContext, mockIntent)

        verify(exactly = 1) { IntentUtil.launchAppFromPackageName(mockContext, packageName) }
        coVerify(exactly = 1) { mockRepository.updateScheduleState(
            scheduleId, ScheduleState.SUCCESSFUL) }
        coVerify(exactly = 0) { mockRepository.updateScheduleState(any(), ScheduleState.FAILED) }
    }

    @Test
    fun `onReceive should update state to FAILED if scheduleId is 0L`() = testScope.runTest {
        every { mockIntent.getLongExtra(
            AppSchedulerConstants.EXTRA_SCHEDULE_ID, 0L) } returns 0L

        receiver.onReceive(mockContext, mockIntent)

        verify(exactly = 0) { IntentUtil.launchAppFromPackageName(any(), any()) }
        coVerify(exactly = 1) { mockRepository.updateScheduleState(0L, ScheduleState.FAILED) }
    }

    @Test
    fun `onReceive should update state to FAILED if packageName is null`() = testScope.runTest {
        every { mockIntent.getStringExtra(
            AppSchedulerConstants.EXTRA_TARGET_APP_PACKAGE_NAME) } returns null

        receiver.onReceive(mockContext, mockIntent)

        verify(exactly = 0) { IntentUtil.launchAppFromPackageName(any(), any()) }
        coVerify(exactly = 1) { mockRepository.updateScheduleState(
            scheduleId, ScheduleState.FAILED) }
    }

    @Test
    fun `onReceive should update state to FAILED if app launch fails`() = testScope.runTest {
        every { IntentUtil.launchAppFromPackageName(
            any(), any()) } throws Exception("Launch failed")

        receiver.onReceive(mockContext, mockIntent)

        coVerify(exactly = 1) { mockRepository.updateScheduleState(
            scheduleId, ScheduleState.FAILED) }
        coVerify(exactly = 0) { mockRepository.updateScheduleState(
            any(), ScheduleState.SUCCESSFUL) }
    }
}