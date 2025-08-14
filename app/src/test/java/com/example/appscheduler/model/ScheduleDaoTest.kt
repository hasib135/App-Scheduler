package com.example.appscheduler.model

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScheduleDaoTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: ScheduleDatabase
    private lateinit var dao: ScheduleDao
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
            state = ScheduleState.SUCCESSFUL,
            title = "Title 2",
            packageName = "packageName 2",
            icon = null,
            scheduledTimeInMillis = 2000
        ),
        Schedule(
            id = 3,
            appName = "Test Schedule 3",
            state = ScheduleState.FAILED,
            title = "Title 3",
            packageName = "packageName 3",
            icon = null,
            scheduledTimeInMillis = 3000
        ),
        Schedule(
            id = 4,
            appName = "Test Schedule 4",
            state = ScheduleState.PENDING,
            title = "Title 4",
            packageName = "packageName 4",
            icon = null,
            scheduledTimeInMillis = 4000
        ),
    )

    private val schedulesForQuery = listOf(
        Schedule(
            id = 1,
            title = "Morning meeting",
            appName = "Calendar",
            packageName = "packageName 1",
            icon = null,
            state = ScheduleState.PENDING,
            scheduledTimeInMillis = System.currentTimeMillis()
        ),
        Schedule(
            id = 2,
            title = "Data backup",
            appName = "Files",
            packageName = "packageName 2",
            icon = null,
            state = ScheduleState.SUCCESSFUL,
            scheduledTimeInMillis = System.currentTimeMillis() - 86400000 // Yesterday
        ),
        Schedule(
            id = 3,
            title = "Email sync",
            appName = "Mail",
            packageName = "packageName 3",
            icon = null,
            state = ScheduleState.FAILED,
            scheduledTimeInMillis = System.currentTimeMillis() - 172800000 // 2 days ago
        )
    )

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ScheduleDatabase::class.java
        ).allowMainThreadQueries()
            .build()

        dao = database.scheduleDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    fun <T> LiveData<T>.getValueSync(): T? {
        var value: T? = null
        val observer = Observer<T> { value = it }
        observeForever(observer)
        removeObserver(observer)
        return value
    }

    @Test
    fun insert() = runTest {
        val schedule =
            Schedule(
                appName = "Test Schedule 1",
                state = ScheduleState.PENDING,
                title = "Title 1",
                packageName = "packageName 1",
                icon = null,
                scheduledTimeInMillis = 1000
            )


        val loaded = dao.insert(schedule)

        assert(loaded == 1L)
    }

    @Test
    fun `getAllScheduleOfState returns correct items`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        val results = dao.getAllScheduleOfState(ScheduleState.PENDING.value).getValueSync()
        println("results: $results")

        assert(results?.size == 2)
        assert(results?.get(0)?.id == schedules[0].id)
        assert(results?.get(1)?.id == schedules[3].id)
    }

    @Test
    fun `getAllScheduleExceptState returns correct items`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        val results = dao.getAllScheduleExceptState(ScheduleState.PENDING.value).getValueSync()

        println("results: $results")
        assert(results?.size == 2)
        assert(results?.get(0)?.id == schedules[2].id)
        assert(results?.get(1)?.id == schedules[1].id)
    }

    @Test
    fun `getStateOfSchedule returns correct state`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        assert(dao.getStateOfSchedule(1) == ScheduleState.PENDING.value)
        assert(dao.getStateOfSchedule(2) == ScheduleState.SUCCESSFUL.value)
        assert(dao.getStateOfSchedule(3) == ScheduleState.FAILED.value)
        assert(dao.getStateOfSchedule(4) == ScheduleState.PENDING.value)
    }

    @Test
    fun `updateState updates correct state`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        assert(dao.getScheduleById(1).state == ScheduleState.PENDING)
        dao.updateState(1, ScheduleState.FAILED.value)
        assert(dao.getScheduleById(1).state == ScheduleState.FAILED)
    }

    @Test
    fun `update method is updating correct schedule`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        assert(dao.getScheduleById(1).scheduledTimeInMillis == 1000L)
        val schedule = Schedule(
            id = schedules[0].id,
            appName = schedules[0].appName,
            state = schedules[0].state,
            title = "new title",
            packageName = schedules[0].packageName,
            icon = schedules[0].icon,
            scheduledTimeInMillis = 1800
            )
        dao.update(schedule)
        val updatedSchedule = dao.getScheduleById(1)
        assert(updatedSchedule.scheduledTimeInMillis == 1800L)
        assert(updatedSchedule.title == "new title")
    }

    @Test
    fun `delete method is removing correct schedule`() = runTest {
        for (schedule in schedules) dao.insert(schedule)

        val deleteCount = dao.delete(schedules[0])

        assert(deleteCount == 1)
    }

    @Test
    fun `searchOnFinishedSchedules should return non-pending items matching query`() = runTest {
        for (schedule in schedulesForQuery) dao.insert(schedule)

        // Test title search
        val titleResults = dao.searchOnFinishedSchedules("backup", ScheduleState.PENDING.value)
            .getValueSync()
        assert(1 == titleResults?.size)
        assert(2L == titleResults?.first()?.id)

        // Test app name search
        val appResults = dao.searchOnFinishedSchedules("Mail", ScheduleState.PENDING.value)
            .getValueSync()
        assert(1 == appResults?.size)
        assert(3L == appResults?.first()?.id)

        // Test state text search
        val stateResults = dao.searchOnFinishedSchedules("SUCCESS", ScheduleState.PENDING.value)
            .getValueSync()
        assert(1 == stateResults?.size)
        assert(2L == stateResults?.first()?.id)
    }

    @Test
    fun `searchOnFinishedSchedules should exclude pending items`() = runTest {
        for (schedule in schedulesForQuery) dao.insert(schedule)

        val results = dao.searchOnFinishedSchedules("meeting", ScheduleState.PENDING.value)
            .getValueSync()
        assert(results.isNullOrEmpty())
    }

    @Test
    fun `searchOnFinishedSchedules should return empty for no matches`() = runTest {
        for (schedule in schedulesForQuery) dao.insert(schedule)

        val results = dao.searchOnFinishedSchedules("nonexistent", ScheduleState.PENDING.value)
            .getValueSync()
        assert(results.isNullOrEmpty())
    }

    @Test
    fun `searchOnFinishedSchedules should be case insensitive`() = runTest {
        for (schedule in schedulesForQuery) dao.insert(schedule)

        val results = dao.searchOnFinishedSchedules("FILE", ScheduleState.PENDING.value)
            .getValueSync()
        assert(1 == results?.size)
        assert(2L == results?.first()?.id)
    }

}