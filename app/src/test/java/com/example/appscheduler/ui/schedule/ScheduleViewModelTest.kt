package com.example.appscheduler.ui.schedule

import android.app.Application
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class ScheduleViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val mockApplication: Application = mockk(relaxed = true)
    private val mockRepository: ScheduleRepository = mockk(relaxed = true)
    private lateinit var viewModel : ScheduleViewModel

    private val schedules = listOf(
        Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.PENDING,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        ),
        Schedule(
            id = 2,
            appName = "Test Schedule 2",
            state = ScheduleState.PENDING,
            title = "Title 2",
            packageName = "packageName 2",
            icon = null,
            scheduledTimeInMillis = 2000
        ),
    )

    @Before
    fun setUp() {
        mockkObject(ScheduleRepository)
        every { ScheduleRepository.getInstance(any()) } returns mockRepository

        val livedata = MutableLiveData(schedules)
        every { mockRepository.getAllPendingSchedule() } returns livedata

        viewModel = ScheduleViewModel(mockApplication)
    }

    @After
    fun tearDown() {
        unmockkObject(ScheduleRepository)
    }

    @Test
    fun `repository should be initialized with application context`() {
        verify(exactly = 1) {
            ScheduleRepository.getInstance(mockApplication.applicationContext)
        }
    }

    @Test
    fun `pendingSchedules should return data from repository`() {
        val pendingSchedules = viewModel.pendingSchedules.value

        assert(pendingSchedules == schedules)
    }


}