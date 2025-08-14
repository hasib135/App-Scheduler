package com.example.appscheduler.ui.finishedschedule

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.model.ScheduleRepository
import com.example.appscheduler.model.ScheduleState
import com.example.appscheduler.ui.schedule.ScheduleViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4


@RunWith(JUnit4::class)
class FinishedScheduleViewModelTest {


    private val mockApplication: Application = mockk(relaxed = true)
    private val mockRepository: ScheduleRepository = mockk(relaxed = true)
    private lateinit var viewModel : FinishedScheduleViewModel

    private val schedules = listOf(
        Schedule(
            id = 1,
            appName = "Test Schedule 1",
            state = ScheduleState.SUCCESSFUL,
            title = "Title 1",
            packageName = "packageName 1",
            icon = null,
            scheduledTimeInMillis = 1000
        ),
        Schedule(
            id = 2,
            appName = "Test Schedule 2",
            state = ScheduleState.FAILED,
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
        every { mockRepository.getAllFinishedSchedule() } returns livedata
        every { mockRepository.getSearchResultOnFinishedSchedules(any()) } returns livedata

        viewModel = FinishedScheduleViewModel(mockApplication)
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
    fun `finishedSchedules should return data from repository`() {
        val pendingSchedules = viewModel.finishedSchedules.value

        assert(pendingSchedules == schedules)
    }


    @Test
    fun `getSearchResultOnFinishedSchedules should return data from repository`() {
        val pendingSchedules = viewModel.getSearchResultOnFinishedSchedules("query").value

        assert(pendingSchedules == schedules)
        verify(exactly = 1) {
            mockRepository.getSearchResultOnFinishedSchedules("query")
        }
    }
}